package id.mangkal.data;

import id.mangkal.scoring.BaseScore;
import id.mangkal.scoring.ScoreKey;

record BaseScoreRow(long cell, ScoreKey key, BaseScore score) {}
