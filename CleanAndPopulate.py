import pandas as pd
import pyodbc

#Import data
df_pass = pd.read_csv("./Data/Transit_Pass-ups_20260928.csv")
df_perf = pd.read_csv("./Data/Transit_On-Time_Performance_Route_Aggregate_Data_20260928.csv",low_memory=False)
df_boardings = pd.read_csv("./Data/Estimated_Daily_Passenger_Activity_20260928.csv",low_memory=False)
df_weather = pd.read_csv("./Data/wpg_transit_weather.csv", low_memory=False)


df_pass["Location"] = df_pass["Location"].apply( 
    lambda ll: (
        f"{float(ll.split('(')[1].rstrip(')').split(' ')[0]):.4f}" + ", " + 
        f"{float(ll.split('(')[1].rstrip(')').split(' ')[1]):.4f}"
        ) if isinstance(ll, str) and "(" in ll else None
    )


# Dates come in MM/DD/YYYY, SQL needs YYYY-MM-DD
df_pass["Date"] = df_pass["Time"].apply(
    lambda d: (
        "-".join(
            [
            d.split(" ")[0].split("/")[2],
            d.split(" ")[0].split("/")[0],
            d.split(" ")[0].split("/")[1]
            ]
        )
    ) if isinstance(d, str) else None
)

#Explicit conversion to datetime, required for sql table population?
df_pass["Date"] = pd.to_datetime(
    df_pass["Date"]
).dt.date


# Splits and removes date
df_pass["Time"] = df_pass["Time"].apply(
    lambda t: (
        ":".join(
            [
            #Converts hour into 24hr time
            str((int(t.split(" ")[1].split(":")[0]) % 12) + 12*int(t.split(" ")[2]=='PM')),
            t.split(" ")[1].split(" ")[0].split(":")[1],
            t.split(" ")[1].split(" ")[0].split(":")[2]
            ]
        )
    ) if isinstance(t, str) else None
)

#Explicit conversion to datetime, required for sql table population?
df_pass["Time"] = pd.to_datetime(
    df_pass["Time"],
    format="%H:%M:%S"
).dt.strftime("%H:%M:%S")

#Restrict features to those in SQL DB
database_fullBus = df_pass[["Pass-Up ID","Location", "Pass-Up Type", "Date", "Time", "Route Number"]]

#Restrict dates to match weather
database_fullBus = database_fullBus[
    database_fullBus["Date"] >= pd.to_datetime("2021-01-01").date()
].copy()

#Remove Duplicate Keys
database_fullBus.drop_duplicates(subset=["Pass-Up ID"], inplace=True)


#Remove commas, cast to int
df_perf["Late Stops"] = df_perf["Late Stops"].apply( 
    lambda s :(int(s.replace(",",""))
        )if isinstance(s, str) else int(s)
)
df_perf["On-Time Stops"] = df_perf["On-Time Stops"].apply( 
    lambda s :(int(s.replace(",",""))
        )if isinstance(s, str) else int(s)
)
df_perf["Early Stops"] = df_perf["Early Stops"].apply( 
    lambda s :(int(s.replace(",",""))
        )if isinstance(s, str) else int(s)
)

#Split period to start and end times
df_perf['Start Time'] = df_perf["Time Period"].apply(lambda s: (s.split("-")[0]))
df_perf['End Time'] = df_perf["Time Period"].apply(lambda s: (s.split("-")[1]))

#Explicit conversion to datetime, required for sql table population?
df_perf["Start Time"] = pd.to_datetime(
    df_perf["Start Time"],
    format="%H:%M"
).dt.strftime("%H:%M:%S")
df_perf["End Time"] = pd.to_datetime(
    df_perf["End Time"],
    format="%H:%M"
).dt.strftime("%H:%M:%S")

#Map '2024 Apr 30 12:00:00 AM' to "2024-04-30"
monthMap = {"Jan":"01", "Feb" : "02", "Mar":"03", "Apr":"04", "May":"05", "Jun":"06", "Jul":"07", "Aug":"08", "Sep":"09", "Oct":"10", "Nov":"11", "Dec":"12"}
df_perf["Date"] = df_perf["Day"].apply( lambda s:
    ( "-".join(
        [
            s.split(" ")[0],
            monthMap.get(s.split(" ")[1]),
            s.split(" ")[2]
        ]
        )
    )
)

#Explicit conversion to datetime, required for sql table population?
df_perf["Date"] = pd.to_datetime(
    df_perf["Date"]
).dt.date

#Restrict features to those in SQL DB
database_performance = df_perf[["Key", "Day Type", "Date", "Late Stops", "On-Time Stops", "Early Stops", "Route Number"]]

#Remove Duplicate Keys
database_performance.drop_duplicates(subset=["Key"], inplace=True)



## Date / Time Cleaning

#Map '2024 Apr 30 12:00:00 AM' to "2024-04-30"
df_boardings["Start Date"] = df_boardings["Schedule Period Start Date"].apply(
    lambda s:(
        "-".join(
            [
                s.split(" ")[0],
                monthMap.get(s.split(" ")[1]),
                s.split(" ")[2]
            ]
        )
    )
)
df_boardings["End Date"] = df_boardings["Schedule Period End Date"].apply(
    lambda s:(
        "-".join(
            [
                s.split(" ")[0],
                monthMap.get(s.split(" ")[1]),
                s.split(" ")[2]
            ]
        )
    )
)


#Explicit conversion to datetime, required for sql table population?
df_boardings["Start Date"] = pd.to_datetime(
    df_boardings["Start Date"]
).dt.date
df_boardings["End Date"] = pd.to_datetime(
    df_boardings["End Date"]
).dt.date

#Restrict features to those in SQL DB
database_boardings = df_boardings[["Start Date", "End Date", "Stop Number", "Time Period", "Average Boardings", "Average Alightings", "Route Number"]]



df_weather["Date"] = df_weather.apply(
    lambda row: str(int(row["year"])) + "-" +
                str(int(row["month"])) + "-" +
                str(int(row["day"])),
    axis=1
)

#Explicit conversion to datetime, required for sql table population?
df_weather["Date"] = pd.to_datetime(
    df_weather["Date"]
).dt.date

#Convert snow to mm, standard with other features
df_weather["snowfall_sum_mm"] = (df_weather["snowfall_sum_cm"]*10).round(2)


#Restrict features to those in sql db
database_weather = df_weather[["Date","temp_mean_C","precip_sum_mm","rain_sum_mm","snowfall_sum_mm"]]

#Remove duplicate keys
database_weather.drop_duplicates(subset=["Date"], inplace=True)

#Remove null values from all(except route) datasets (now that theyve been reduced)
for df in [database_boardings, database_fullBus, database_performance, database_weather]:
    df.dropna(inplace = True)
    df.drop_duplicates(inplace = True)

#DATE THRESHOLDS (of those with dates)
minDate = max([
    database_boardings["Start Date"].min(),
    database_fullBus["Date"].min(),
    database_performance["Date"].min(),
    database_weather["Date"].min()
])

maxDate = min([
    database_boardings["End Date"].max(),
    database_fullBus["Date"].max(),
    database_performance["Date"].max(),
    database_weather["Date"].max()
])

# FILTER DATABASES
database_boardings = database_boardings[
    (database_boardings["Start Date"] >= minDate) &
    (database_boardings["Start Date"] <= maxDate)
]
database_fullBus = database_fullBus[
    (database_fullBus["Date"] >= minDate) &
    (database_fullBus["Date"] <= maxDate)
]
database_performance = database_performance[
    (database_performance["Date"] >= minDate) &
    (database_performance["Date"] <= maxDate)
]
database_weather = database_weather[
    (database_weather["Date"] >= minDate) &
    (database_weather["Date"] <= maxDate)
]

#Populate Route
database_route = pd.concat([
    df_perf[["Route Number", "Route Name", "Route Destination"]], 
    database_fullBus[["Route Number"]],
    database_boardings[["Route Number"]]
    ], ignore_index=True
)
#Drop Null from Route
database_route.dropna(subset=["Route Number"], inplace = True)
database_route.drop_duplicates(subset=["Route Number"], inplace=True)
database_route["Route Name"] = database_route["Route Name"].fillna("Unknown")
database_route["Route Destination"] = database_route["Route Destination"].fillna("Unknown")

## Write cleaned csv 
database_boardings.to_csv("./CleanedData/boardings.csv", index=False)
database_fullBus.to_csv("./CleanedData/fullbus.csv", index=False)
database_performance.to_csv("./CleanedData/performance.csv", index=False)
database_weather.to_csv("./CleanedData/weather.csv", index=False)
database_route.to_csv("./CleanedData/route.csv", index=False)


## CREATE TABLES

### DATABASE POPULATION 
print("Beginning Database Connection")
conn = pyodbc.connect(
    "DRIVER={ODBC Driver 18 for SQL Server};"
    "SERVER=uranium.cs.umanitoba.ca;"
    "DATABASE=cs3380;"
    "UID=brules;"
    "PWD=8025008;"
    "TrustServerCertificate=yes;"
)

cursor = conn.cursor()
cursor.fast_executemany = True
print("Connected")

print("Populating Route")
cursor.executemany("""
    INSERT INTO Route
        (routeNumber, name, destination)
    VALUES (?, ?, ?)
""", list(database_route.itertuples(index=False, name=None)))

conn.commit()

print("Populating Weather")
cursor.executemany("""
    INSERT INTO Weather
        (weatherDate, meanTemperature, precipitationSum,
        rainSum, snowfallSum)
    VALUES (?, ?, ?, ?, ?)
""", list(database_weather.itertuples(index=False, name=None)))

conn.commit()


print("Populating FullBus")
cursor.executemany("""
    INSERT INTO FullBus
        (passUpID, location, passUpType, date, time, routeNumber)
    VALUES (?, ?, ?, ?, ?, ?)
""", list(database_fullBus.itertuples(index=False, name=None)))

conn.commit()

print("Populating Ontime Performance")
cursor.executemany("""
    INSERT INTO OnTimePerformance
        (performanceID, dayType, date, lateStops,
        onTimeStops, earlyStops, routeNumber)
    VALUES (?, ?, ?, ?, ?, ?, ?)
""", list(database_performance.itertuples(index=False, name=None)))

conn.commit()


print("Populating Boardings (large dataset)")

cursor.executemany("""
    INSERT INTO Boardings
        (startDate, endDate, stopNumber, timeOfDay,
        averageBoardings, averageAlightings, routeNumber)
    VALUES (?, ?, ?, ?, ?, ?, ?)
""", list(database_boardings.itertuples(index=False, name=None)))


conn.commit()
cursor.close()
conn.close()

print("Completed Successfully")