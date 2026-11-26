package id.mangkal.plan;

import id.mangkal.map.CellQuality;
import id.mangkal.scoring.DayType;
import id.mangkal.scoring.ScoreInputs;

record SlotScore(double value, ScoreInputs inputs, CellBase base, CellQuality quality, DayType dayType, int hour) {}
