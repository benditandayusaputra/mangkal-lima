import csv
from pathlib import Path

import duckdb
import shapely

from categories import CategoryMatch
from osm_source import RawPoi

OVERTURE = 'OVERTURE'
FOURSQUARE = 'FSQ'
FOURSQUARE_DATASET = 'Foursquare'
MIN_CONFIDENCE = 0.5
CLOSED_STATUSES = ('permanently_closed', 'temporarily_closed')

PLACES_QUERY = """
SELECT id, name, hierarchy, sources, lat, lng
FROM read_parquet($path)
WHERE confidence >= $min_confidence
  AND coalesce(operating_status, 'open') NOT IN ($closed, $temporarily_closed)
  AND name IS NOT NULL
"""


def load_term_rules(path: Path) -> dict[str, CategoryMatch]:
    with path.open(encoding='utf-8', newline='') as source:
        return {row['term']: CategoryMatch(row['category'], row['competes_with']) for row in csv.DictReader(source)}


def classify(hierarchy, rules: dict[str, CategoryMatch]) -> CategoryMatch | None:
    for term in reversed(hierarchy or []):
        if term in rules:
            return rules[term]
    return None


def provenance(place_id: str, sources) -> tuple[str, str]:
    for source in sources or []:
        if source.get('dataset') == FOURSQUARE_DATASET and source.get('record_id'):
            return FOURSQUARE, source['record_id']
    return OVERTURE, place_id


def read_overture(path: Path, rules: dict[str, CategoryMatch]) -> list[RawPoi]:
    parameters = {
        'path': str(path),
        'min_confidence': MIN_CONFIDENCE,
        'closed': CLOSED_STATUSES[0],
        'temporarily_closed': CLOSED_STATUSES[1],
    }
    pois = []
    for place_id, name, hierarchy, sources, lat, lng in duckdb.execute(PLACES_QUERY, parameters).fetchall():
        found = classify(hierarchy, rules)
        if found is None:
            continue
        source, source_id = provenance(place_id, sources)
        clean = ' '.join(name.split())
        pois.append(RawPoi(source, source_id, clean, found.category, found.competes_with, shapely.Point(lng, lat)))
    return pois
