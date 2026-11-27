use cs3380;
ALTER USER brules
WITH DEFAULT_SCHEMA = brules;



-- On-Time performance by day of week
-- An analyst could use this to understand transit demand per day.
-- SELECT dayType,
-- SUM(o.LateStops) AS TotalLateStops,
-- SUM(o.EarlyStops + o.OntimeStops + o.LateStops) AS TotalStops,
-- ROUND(100*(1.0*SUM(o.LateStops) / SUM(o.EarlyStops + o.OntimeStops + o.LateStops)),2) AS AverageLatePercentage
-- FROM OnTimePerformance o 
-- GROUP BY o.dayType



-- Pass-ups by month (All years included)
-- Helpful for seeing what time of year most pass-ups occur..

-- SELECT
--     MONTH(fb.Date) AS Month,
--     COUNT(*) AS pass_ups
-- FROM FullBus AS fb
-- GROUP BY MONTH(fb.Date)
-- ORDER BY Month;


-- Pass-ups by hour of day by year
-- See when the most pass-ups occur based on hour of day per year.

-- SELECT
-- 	DATEPART(YEAR, fb.Date) AS year,
-- 	DATEPART(HOUR, fb.Time) AS hour,
-- 	COUNT(*) AS pass_ups
-- FROM
-- 	FullBus AS fb
-- GROUP BY
-- 	DATEPART(YEAR, fb.Date), DATEPART(HOUR, fb.Time)
-- ORDER BY 
--  DATEPART(YEAR, fb.Date), DATEPART(HOUR, fb.Time);

