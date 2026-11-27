PYTHON ?= python3
JAVA_EXTRACT_URL := https://download.geofabrik.de/asia/indonesia/java-latest.osm.pbf
SERVICE_BBOX := 106.68,-6.43,106.95,-6.14

.PHONY: all test

all: seed/cells.csv

raw/overture_places.parquet:
	cd prep && $(PYTHON) fetch_overture.py $(SERVICE_BBOX) ../$@

osm/java.osm.pbf:
	mkdir -p osm
	curl -L --fail -o $@ $(JAVA_EXTRACT_URL)

osm/jakarta.osm.pbf: osm/java.osm.pbf
	osmium extract --strategy smart -b $(SERVICE_BBOX) $< -o $@ --overwrite

seed/cells.csv: osm/jakarta.osm.pbf raw/overture_places.parquet prep/build_seed.py prep/overture_source.py prep/dedupe.py prep/category_map_overture.csv prep/osm_source.py prep/stops.py prep/geo.py prep/categories.py prep/category_map.csv
	cd prep && $(PYTHON) build_seed.py ../osm/jakarta.osm.pbf ../raw/overture_places.parquet ../seed

test:
	cd prep && $(PYTHON) -m unittest
