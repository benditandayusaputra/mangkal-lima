import csv
from dataclasses import dataclass
from pathlib import Path

ANY_VALUE = '*'


@dataclass(frozen=True)
class CategoryRule:
    key: str
    value: str
    category: str
    competes_with: str


@dataclass(frozen=True)
class CategoryMatch:
    category: str
    competes_with: str


def load_rules(path: Path) -> list[CategoryRule]:
    with path.open(encoding='utf-8', newline='') as source:
        return [
            CategoryRule(row['key'], row['value'], row['category'], row['competes_with'])
            for row in csv.DictReader(source)
        ]


def match(rules: list[CategoryRule], tags) -> CategoryMatch | None:
    for rule in rules:
        value = tags.get(rule.key)
        if value is None:
            continue
        if rule.value == ANY_VALUE or rule.value == value:
            return CategoryMatch(rule.category, rule.competes_with)
    return None
