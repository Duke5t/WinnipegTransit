--#SQLServer
use cs3380;
ALTER USER brules
WITH DEFAULT_SCHEMA = brules;




-- -- On-Time performance by type of day
-- -- An analyst could use this to understand transit demand per day.
-- SELECT dayType,
-- SUM(o.LateStops) AS TotalLateStops,
-- SUM(o.EarlyStops + o.OntimeStops + o.LateStops) AS TotalStops,
-- ROUND(100*(1.0*SUM(o.LateStops) / SUM(o.EarlyStops + o.OntimeStops + o.LateStops)),2) AS AverageLatePercentage
-- FROM OnTimePerformance o 
-- GROUP BY o.dayType
-- ORDER BY AverageLatePercentage DESC;




-- -- Pass-ups by month (All years included)
-- -- Helpful for seeing what time of year most pass-ups occur..
-- SELECT
--     MONTH(fb.Date) AS Month,
--     COUNT(*) AS pass_ups
-- FROM FullBus AS fb
-- GROUP BY MONTH(fb.Date)
-- ORDER BY COUNT(*) DESC;


-- -- Pass-ups by hour of day by year
-- -- See when the most pass-ups occur based on hour of day per year.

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

-- -- Given a route, select top 3 timeofday with most average boardings
-- -- See the busiest times for a given route. This query takes a route number.
-- -- REPLACE 'BLUE' with a variable for a route number

-- SELECT TOP(3)
--     b.TimeofDay,
--     ROUND(AVG(b.averageBoardings), 2) AS AverageBoardings,
--     r.RouteNumber
-- FROM Boardings b
-- JOIN Route r
--     ON b.routeNumber = r.routeNumber
-- WHERE r.routeNumber = 'BLUE'
-- GROUP BY b.TimeofDay, r.routeNumber
-- ORDER BY AVG(averageBoardings) DESC;


-- -- Late stops given a minimum amount of snowfall
-- -- See the late performance (late/total) given snowfall was over X centimetres. This query takes a minimum number of centimetres of snow. 
-- -- REPLACE 8.8 with a variable for snowfall sum per day


-- SELECT
--     r.routeNumber,
--     SUM(o.lateStops) AS TotalLateStops,
--     SUM(o.earlyStops + o.ontimeStops + o.lateStops) AS TotalStops,
--     ROUND(1.0*SUM(o.lateStops) / (1.0*SUM(o.earlyStops + o.ontimeStops + o.lateStops)), 2) AS AverageLateRate
-- FROM OnTimePerformance o
-- JOIN Route r
--     ON o.routeNumber = r.routeNumber
-- JOIN Weather w
--     ON o.date = w.weatherDate
-- WHERE w.snowfallSum > 0
-- GROUP BY r.RouteNumber



-- -- Select all routes that have an average late rate (late/total) over 0.05
-- -- See what routes have a 'high' proportion of late buses.
-- -- REPLACE 0.05 with a variable representing late ratio

-- SELECT
--     r.routeNumber,
--     SUM(o.lateStops) AS TotalLateStops,
--     SUM(o.earlyStops + o.ontimeStops + o.lateStops) AS TotalStops,
--     ROUND(SUM(o.lateStops) / (1.0*SUM(o.earlyStops + o.ontimeStops + o.lateStops)), 2) AS AverageLateRate
-- FROM OnTimePerformance o
-- JOIN Route r
--     ON o.routeNumber = r.routeNumber
-- GROUP BY
--     r.routeNumber
-- HAVING
--     (SUM(o.LateStops) / (1.0*SUM(o.EarlyStops + o.OntimeStops + o.LateStops))) > 0.05
-- ORDER BY AverageLateRate DESC


-- -- Select top 10 busiest stops based on how many people get off the bus

-- SELECT TOP(10)
--     stopNumber,
--     ROUND(AVG(averageAlightings), 2) AS AverageAlightings
-- FROM Boardings
-- GROUP BY stopNumber
-- ORDER BY averageAlightings DESC;

-- -- Select top 10 best routes for on-time performance
-- -- An analyst can quickly get a summary of the best performing routes based on how often the route is on-time.

-- SELECT TOP(10)
--     r.routeNumber,
--     r.name,
--     r.destination,
--     SUM(o.earlyStops) AS TotalEarly,
--     SUM(o.ontimeStops) AS TotalOntime,
--     SUM(o.lateStops) AS TotalLate,
--     SUM(o.earlyStops + o.ontimeStops + o.lateStops) AS TotalStops,
--     ROUND(100.0 * SUM(o.ontimeStops) / SUM(o.earlyStops + o.ontimeStops + o.lateStops), 2) AS OntimePercentage
-- FROM OnTimePerformance o
-- JOIN Route r
--     ON o.RouteNumber = r.RouteNumber
-- GROUP BY
--     r.RouteNumber,
--     r.Name,
--     r.Destination
-- ORDER BY OntimePercentage DESC;

-- -- Proportion of stops that were on-time for days with a minimum temperature T, given the year Y
-- -- Analysts can see how temperature affects on-time performance. The analyst must input a minimum temperature T and a year Y.
-- -- REPLACE 2024 and 12.4 with variables representing year and average temperature 

-- SELECT
--     r.name,
--     AVG(w.meanTemperature) AS MeanTemperature,
--     ROUND(100.0 * SUM(o.ontimeStops) / SUM(o.earlyStops + o.ontimeStops +
--     o.lateStops), 2) AS OnTimePercentage
-- FROM OnTimePerformance o
-- JOIN Weather w ON o.Date = w.weatherDate 
-- JOIN Route r ON o.RouteNumber = r.routeNumber
-- WHERE YEAR(o.date) = 2024 AND w.meanTemperature > 12.4
-- GROUP BY r.name
-- ORDER BY OnTimePercentage DESC


-- -- Total late stops of a route given a maximum mean temperature
-- -- Understand how temperature affects total late stops per route. The user would have to input a maximum temperature T.
-- -- REPALCE 12.4 with a variable for temperature
-- -- (I dont know if this one is very valuable, the values are very large)

-- SELECT
--     o.routeNumber, 
--     SUM(o.lateStops) as TotalLateStops
-- FROM OnTimePerformance o
-- JOIN Weather w
--     ON w.weatherDate = o.date
-- WHERE w.meanTemperature < 12.4
-- GROUP BY o.routeNumber
-- ORDER BY TotalLateStops DESC
