create extension if not exists postgis;
create extension if not exists citext;

create table app_users (
  id uuid primary key,
  email citext unique,
  phone_e164 text unique,
  password_hash text,
  role text not null check (role in ('VENDOR','COMPANION','ADMIN','SUPERADMIN')),
  display_name text not null,
  created_at timestamptz not null default now(),
  disabled_at timestamptz
);

create table vendors (
  id uuid primary key,
  user_id uuid unique references app_users(id) on delete set null,
  nickname text not null,
  product text not null check (product in ('KOPI','MINUMAN','JAJANAN','MAKANAN_BERAT','BUAH','LAINNYA')),
  vehicle text not null check (vehicle in ('GEROBAK','SEPEDA','MOTOR')),
  age_group text not null check (age_group in ('UNDER_60','AGE_60_PLUS')),
  home geography(Point,4326) not null,
  home_cell bigint not null,
  work_start time not null,
  work_end time not null,
  work_days smallint not null default 127,
  wa_phone_e164 text,
  send_to_companion boolean not null default false,
  reminders_enabled boolean not null default true,
  trial_opt_in boolean not null default false,
  baseline_report real not null default 0,
  status text not null default 'ACTIVE' check (status in ('ACTIVE','PAUSED','DELETED')),
  is_demo boolean not null default false,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);
create index vendors_home_gix on vendors using gist (home);

create table companion_links (
  companion_id uuid not null references app_users(id) on delete cascade,
  vendor_id uuid not null references vendors(id) on delete cascade,
  relation text,
  created_at timestamptz not null default now(),
  primary key (companion_id, vendor_id)
);

create table consents (
  id uuid primary key,
  vendor_id uuid not null references vendors(id) on delete cascade,
  kind text not null check (kind in ('DATA_PROCESSING','WHATSAPP','PILOT_STUDY')),
  granted_by uuid references app_users(id),
  granted_at timestamptz not null,
  revoked_at timestamptz
);

create table login_links (
  token_hash bytea primary key,
  user_id uuid not null references app_users(id) on delete cascade,
  expires_at timestamptz not null,
  used_at timestamptz
);

create table h3_cells (
  cell bigint primary key,
  boundary geography(Polygon,4326) not null,
  center geography(Point,4326) not null,
  kelurahan text,
  poi_count integer not null default 0,
  in_service_area boolean not null default true
);

create table pois (
  id uuid primary key,
  source text not null check (source in ('FSQ','OVERTURE','OSM','ADMIN')),
  source_id text not null,
  name text,
  category text not null,
  competes_with text,
  geom geography(Point,4326) not null,
  cell bigint not null references h3_cells(cell),
  unique (source, source_id)
);
create index pois_cell_idx on pois (cell);
create index pois_geom_gix on pois using gist (geom);

create table stop_points (
  id uuid primary key,
  kind text not null check (kind in ('JALAN_LINGKUNGAN','LOKBIN','LOKSEM','TITIK_MITRA')),
  label text not null,
  geom geography(Point,4326) not null,
  cell bigint not null references h3_cells(cell),
  osm_way_id bigint,
  sheltered boolean not null default false,
  capacity smallint,
  source text not null check (source in ('OSM','ADMIN')),
  active boolean not null default true
);
create index stop_points_cell_idx on stop_points (cell) where active;
create index stop_points_geom_gix on stop_points using gist (geom);

create table partner_spots (
  stop_point_id uuid primary key references stop_points(id) on delete cascade,
  owner_name text not null,
  contact text,
  open_from time,
  open_to time,
  fee_per_day integer,
  note text
);

create table zones (
  id uuid primary key,
  kind text not null check (kind in ('LARANGAN','KORIDOR_PENERTIBAN','LAPORAN_BERTUAN')),
  name text not null,
  geom geography(Geometry,4326) not null,
  buffer_m integer not null default 0,
  valid_from timestamptz not null default now(),
  valid_to timestamptz,
  status text not null check (status in ('ACTIVE','PENDING','REJECTED')),
  source text not null check (source in ('OSM','ADMIN','REPORT')),
  created_by uuid references app_users(id),
  note text,
  created_at timestamptz not null default now()
);
create index zones_geom_gix on zones using gist (geom);

create table events (
  id uuid primary key,
  name text not null,
  center geography(Point,4326) not null,
  radius_m integer not null check (radius_m between 50 and 3000),
  starts_at timestamptz not null,
  ends_at timestamptz not null,
  demand_multiplier real not null check (demand_multiplier between 0 and 3),
  created_by uuid references app_users(id)
);

create table holidays (
  day date primary key,
  name text not null,
  kind text not null check (kind in ('LIBUR','RAMADAN'))
);

create table model_versions (
  id text primary key,
  params jsonb not null,
  data_version text not null,
  created_at timestamptz not null default now()
);

create table cell_base_score (
  model_version text not null references model_versions(id),
  product text not null,
  day_type text not null check (day_type in ('WEEKDAY','SATURDAY','SUNDAY','HOLIDAY','RAMADAN')),
  hour smallint not null check (hour between 0 and 23),
  cell bigint not null,
  demand real not null,
  competitors real not null,
  top_components jsonb not null,
  primary key (model_version, product, day_type, hour, cell)
);

create table weather_hourly (
  grid_key text not null,
  hour_at timestamptz not null,
  precip_mm real,
  precip_prob smallint,
  temp_c real,
  fetched_at timestamptz not null,
  primary key (grid_key, hour_at)
);

create table daily_plans (
  id uuid primary key,
  vendor_id uuid not null references vendors(id) on delete cascade,
  plan_date date not null,
  version integer not null,
  status text not null check (status in ('ACTIVE','SUPERSEDED','DAY_OFF','SOLD_OUT','CANCELLED')),
  model_version text not null,
  change_reason text,
  generated_at timestamptz not null,
  unique (vendor_id, plan_date, version)
);
create unique index daily_plans_one_active on daily_plans (vendor_id, plan_date) where status = 'ACTIVE';

create table plan_stops (
  id uuid primary key,
  plan_id uuid not null references daily_plans(id) on delete cascade,
  route text not null check (route in ('MAIN','BACKUP')),
  seq smallint not null,
  stop_point_id uuid not null references stop_points(id),
  cell bigint not null,
  starts_at timestamptz not null,
  ends_at timestamptz not null,
  score real not null,
  components jsonb not null,
  reasons text[] not null,
  confidence text not null check (confidence in ('PERKIRAAN','DIDUKUNG_LAPORAN')),
  is_trial boolean not null default false,
  unique (plan_id, route, seq)
);

create view v_occupancy as
select p.plan_date, s.cell, v.product,
       extract(hour from s.starts_at at time zone 'Asia/Jakarta')::smallint as hour,
       count(*) as vendors
from plan_stops s
join daily_plans p on p.id = s.plan_id and p.status = 'ACTIVE'
join vendors v on v.id = p.vendor_id
where s.route = 'MAIN'
group by 1, 2, 3, 4;

create table reports (
  id uuid primary key,
  vendor_id uuid references vendors(id) on delete set null,
  plan_stop_id uuid references plan_stops(id) on delete set null,
  cell bigint not null,
  product text not null,
  hour smallint not null,
  day_type text not null,
  value smallint not null check (value in (-1, 0, 1)),
  relative_value real not null,
  weight real not null,
  source text not null check (source in ('WHATSAPP','WEB','COMPANION','SIMULATOR','INTERVIEW')),
  flagged boolean not null default false,
  created_at timestamptz not null default now(),
  unique (vendor_id, plan_stop_id)
);

create table cell_quality (
  cell bigint not null,
  product text not null,
  hour_bucket text not null check (hour_bucket in ('PAGI','SIANG','SORE','MALAM')),
  day_class text not null check (day_class in ('WEEKDAY','WEEKEND')),
  n integer not null,
  mean_relative real not null,
  updated_at timestamptz not null,
  primary key (cell, product, hour_bucket, day_class)
);

create table conversations (
  id uuid primary key,
  channel text not null check (channel in ('WHATSAPP','SIMULATOR')),
  external_id text not null,
  vendor_id uuid references vendors(id) on delete set null,
  state text not null,
  context jsonb not null default '{}',
  last_inbound_at timestamptz,
  unique (channel, external_id)
);

create table messages (
  id uuid primary key,
  conversation_id uuid not null references conversations(id) on delete cascade,
  direction text not null check (direction in ('IN','OUT')),
  provider_message_id text unique,
  kind text not null,
  body jsonb not null,
  status text not null,
  error text,
  created_at timestamptz not null default now()
);

create table outbox_jobs (
  id uuid primary key,
  kind text not null check (kind in ('SEND_TEMPLATE','SEND_SESSION','ASK_REPORT','GENERATE_AUDIO','REPLAN')),
  payload jsonb not null,
  run_at timestamptz not null,
  status text not null check (status in ('PENDING','RUNNING','DONE','FAILED','CANCELLED')),
  attempts smallint not null default 0,
  locked_until timestamptz,
  last_error text,
  dedupe_key text unique,
  created_at timestamptz not null default now()
);
create index outbox_due_idx on outbox_jobs (run_at) where status = 'PENDING';

create table audio_assets (
  id uuid primary key,
  plan_id uuid not null references daily_plans(id) on delete cascade,
  path text not null,
  duration_ms integer not null,
  provider_media_id text,
  created_at timestamptz not null default now(),
  expires_at timestamptz not null
);

create table voice_intakes (
  id uuid primary key,
  conversation_id uuid not null references conversations(id) on delete cascade,
  transcript text,
  extracted jsonb,
  status text not null check (status in ('TRANSCRIBED','CONFIRMED','REJECTED','FAILED')),
  created_at timestamptz not null default now()
);

create table sim_sessions (
  id uuid primary key,
  token_hash bytea not null unique,
  vendor_id uuid not null references vendors(id) on delete cascade,
  sim_clock timestamptz not null,
  expires_at timestamptz not null,
  created_at timestamptz not null default now()
);

create table interview_records (
  id uuid primary key,
  interviewed_on date not null,
  respondent_code text not null,
  product text not null,
  vehicle text not null,
  age_group text not null,
  spot geography(Point,4326) not null,
  cell bigint not null,
  hour_from smallint not null,
  hour_to smallint not null,
  label text not null check (label in ('RAMAI','BIASA','SEPI','DIHINDARI')),
  reason text
);

create table eval_runs (
  id uuid primary key,
  model_version text not null,
  metrics jsonb not null,
  created_at timestamptz not null default now()
);

create table audit_logs (
  id bigserial primary key,
  actor_id uuid,
  action text not null,
  entity text not null,
  entity_id text,
  meta jsonb,
  at timestamptz not null default now()
);
