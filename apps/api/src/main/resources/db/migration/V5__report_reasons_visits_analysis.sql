alter table reports
  add column reason text check (reason in ('SEPI_ORANG','BANYAK_SAINGAN','HUJAN','DILARANG_ATAU_PUNGUTAN','TIDAK_SAMPAI','LAINNYA')),
  add column note text check (char_length(note) <= 280),
  add column reason_at timestamptz,
  add column counts_for_quality boolean not null default true;

create table stop_visits (
  id uuid primary key,
  vendor_id uuid references vendors(id) on delete set null,
  plan_stop_id uuid references plan_stops(id) on delete set null,
  visit_date date not null,
  cell bigint not null,
  product text not null,
  status text not null check (status in ('DIDATANGI','TIDAK_DIDATANGI','TIDAK_DIKETAHUI','DI_LUAR_JADWAL')),
  evidence text not null check (evidence in ('LAPORAN','LOKASI','ALASAN_TIDAK_SAMPAI','TANPA_KABAR')),
  report_id uuid references reports(id) on delete set null,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);
create unique index stop_visits_planned on stop_visits (vendor_id, plan_stop_id) where plan_stop_id is not null;
create index stop_visits_vendor_date on stop_visits (vendor_id, visit_date desc);

create table day_outcomes (
  vendor_id uuid not null references vendors(id) on delete cascade,
  day date not null,
  outcome text not null check (outcome in ('LEBIH_LAKU','SAMA','KURANG_LAKU')),
  source text not null check (source in ('WHATSAPP','WEB','COMPANION','SIMULATOR')),
  created_at timestamptz not null default now(),
  primary key (vendor_id, day)
);

create table competition_feedback (
  cell bigint not null,
  product text not null,
  hour_bucket text not null check (hour_bucket in ('PAGI','SIANG','SORE','MALAM')),
  n integer not null,
  updated_at timestamptz not null,
  primary key (cell, product, hour_bucket)
);

create table analysis_actions (
  id uuid primary key,
  stop_point_id uuid not null references stop_points(id) on delete cascade,
  product text,
  action text not null check (action in ('TURUNKAN_PRIORITAS','TANDAI_SAINGAN','ABAIKAN')),
  note text check (char_length(note) <= 280),
  actor_id uuid not null references app_users(id),
  created_at timestamptz not null default now(),
  revoked_at timestamptz
);
create index analysis_actions_active on analysis_actions (stop_point_id) where revoked_at is null;

create table analysis_reports (
  id uuid primary key,
  period_start date not null,
  period_end date not null,
  model_version text not null,
  summary jsonb not null,
  missed_stops jsonb not null,
  created_at timestamptz not null default now(),
  unique (period_start, period_end, model_version)
);

alter table outbox_jobs drop constraint outbox_jobs_kind_check;
alter table outbox_jobs add constraint outbox_jobs_kind_check
  check (kind in ('SEND_TEMPLATE','SEND_SESSION','ASK_REPORT','GENERATE_AUDIO','REPLAN','ASK_DAY_OUTCOME'));

alter table sim_sessions add column persona text not null default 'PAK_DARTO'
  check (persona in ('PAK_DARTO','BU_NARTI','MAS_RIAN'));

create table seed_loads (
  data_version text primary key,
  loaded_at timestamptz not null default now()
);

create index plan_stops_plan_idx on plan_stops (plan_id);
create index reports_cell_idx on reports (cell, product, hour);
create index outbox_sim_idx on outbox_jobs ((payload ->> 'simSessionId')) where status = 'PENDING';
