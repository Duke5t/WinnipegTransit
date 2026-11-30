# COMP 3380 Group 12 Transit Database

## EDA
./EDA/ files are an isolate interaction file for the devs to visualize the data format, types, unique data, etc. 

## Weather API
The ./weatherAPI/get_wpg_weather.py file interacts with openmeteo api to create a csv file containing weather information for winnipeg between 2021 and 2026

## Data Cleaning
CleaningAndPopulate, notebook and python scripts complete identical tasks, script is used for interface interaction.

## Populating the Database
First run DBCreate.sql to drop current tables and create new tables
Second run CleanAndPopulate.py to populate the tables with csv data.

## Running The Interface
First you must compile the project before running the interface, you can do with by using the following command:
```
make
```

Afterwhich, you can run our project interface using the following command

```
java -cp .:mssql-jdbc-11.2.0.jre11.jar COMP3380DB
```