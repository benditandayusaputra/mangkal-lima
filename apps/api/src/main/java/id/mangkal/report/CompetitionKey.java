package id.mangkal.report;

import id.mangkal.scoring.HourBucket;
import id.mangkal.scoring.ProductType;

record CompetitionKey(long cell, ProductType product, HourBucket bucket) {}
