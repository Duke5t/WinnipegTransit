# Transit Database
This project is designed to interact with the UofM Uranium Server. In leiu of this access, the project requires connections be modified to interact with another SQL server. Change:
DBCreate to include new use and connection
conn = pyodbc.connect() ~line209 CleanAndPopulate.py
conn = pyodbc.connect() CleanAndPopulate.ipynf
connection in interface

The goal is to construct a database on Winnipeg transit performance and statistics over the period of 2023-2026. 
Data is sourced from openmeteo.com and wpgtransit data.winnipeg.ca. 
The project integrates these datasets through an ETL pipeline, which cleans, transforms, and loads the data into a relational SQL Server database.
A command-line interface (CLI) is provided to allow users to interact with the database and retrieve transit performance statistics through SQL queries.

## Requirements 
Dependencies for CleanAndPopulate.py include:
pandas
pyodbc
Should these dependencies be unavailable, the program has a redundancy which will run without them.

## EDA
./EDA/ files are an isolate interaction file for the devs to visualize the data format, types, unique data, etc. 

## Weather API
The ./weatherAPI/get_wpg_weather.py file interacts with openmeteo api to create a csv file containing weather information for winnipeg between 2021 and 2026

## Data Cleaning
CleaningAndPopulate, two versions exist: the jupyter notebook used for ease of data checks and the python script is used for interface interaction. 
The EDA and notebook go into further detail of how data cleaning was handled, but a summary of steps:
- Datasets were evaluated for time range, date range, complete data, interactions.
- Supplementary weather data was added to conform to criteria and add interactions.
- Unique values identified and DB keys selected.
- Unit conversions, string and date formatting
- Data truncated to features only
- Null values removed
- Composed table: 'Routes' and filled Null values 
- Type check for all variables
- Foreign keys checked to ensure DB consistency

Once these steps were completed, DB population runs

## Populating the Database
While connected to Uranium, the Database can be populated via the interface command 'ld-data'.

Loading data is attempted initially via python script CleanAndPopulate.py, should dependencies fail, the contingency Java loader takes over to load the cleaned data.

## Running The Interface
First you must compile the project before running the interface, you can do with by using the following command:
```
make
```

Afterwhich, you can run our project interface using the following command

```
java -cp .:mssql-jdbc-11.2.0.jre11.jar COMP3380DB
```


If running on Aviary, use the following command:
```
make run
```