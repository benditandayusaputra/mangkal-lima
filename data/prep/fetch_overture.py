import argparse
from pathlib import Path

import duckdb

OVERTURE_RELEASE = '2026-11-18.0'
OVERTURE_BUCKET_REGION = 'us-west-2'
PLACES_PATH = 's3://overturemaps-us-west-2/release/{release}/theme=places/type=place/*'

PLACES_QUERY = """
COPY (
    SELECT id, names.primary AS name, taxonomy.hierarchy AS hierarchy, confidence, operating_status,
           sources, ST_Y(geometry) AS lat, ST_X(geometry) AS lng
    FROM read_parquet($places, hive_partitioning = 1)
    WHERE bbox.xmin BETWEEN $west AND $east AND bbox.ymin BETWEEN $south AND $north
) TO {target} (FORMAT parquet)
"""


def bounding_box(text: str) -> dict[str, float]:
    west, south, east, north = (float(part) for part in text.split(','))
    return {'west': west, 'south': south, 'east': east, 'north': north}


def fetch(bbox: dict[str, float], target: Path) -> None:
    connection = duckdb.connect()
    connection.execute('INSTALL spatial; LOAD spatial; INSTALL httpfs; LOAD httpfs;')
    connection.execute(f"SET s3_region = '{OVERTURE_BUCKET_REGION}'")
    target.parent.mkdir(parents=True, exist_ok=True)
    quoted_target = "'" + str(target).replace("'", "''") + "'"
    places = PLACES_PATH.format(release=OVERTURE_RELEASE)
    connection.execute(PLACES_QUERY.format(target=quoted_target), {'places': places, **bbox})
    count = connection.execute('SELECT count(*) FROM read_parquet($target)', {'target': str(target)}).fetchone()
    print(f'Overture {OVERTURE_RELEASE}: {count[0]} places')


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description='Download Overture places inside a bounding box.')
    parser.add_argument('bbox', help='west,south,east,north')
    parser.add_argument('target', type=Path)
    arguments = parser.parse_args()
    fetch(bounding_box(arguments.bbox), arguments.target)
