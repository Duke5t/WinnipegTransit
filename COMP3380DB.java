import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Properties;
import java.util.Scanner;
import java.util.ArrayList;
import java.io.BufferedReader;

public class COMP3380DB {

    // ================================ MAIN ================================  //
    public static void main(String[] args) {

		// Setup the (username, password) for the SQL database from the 'auth.cfg' file
        Properties prop = new Properties();
        String fileName = "auth.cfg";

        try 
		{
			// Attempt to load the config file
            FileInputStream configFile = new FileInputStream(fileName);
            prop.load(configFile);
            configFile.close();

        } catch (FileNotFoundException ex) 
		{
			// If the file could not be found throw an error
            System.out.println("Could not find config file.");
            System.exit(1);
        } catch (IOException ex) 
		{
			// If the file could not be read throw an error
            System.out.println("Error reading config file.");
            System.exit(1);
        }

		// Read the (username, password) from the config file
        String username = (prop.getProperty("username"));
        String password = (prop.getProperty("password"));

		// If either username or password is null print an error and terminate
        if (username == null || password == null){
            System.out.println("Username or password not provided.");
            System.exit(1);
        }

		// Define our database
		TransitDatabase database = new TransitDatabase(username, password);

		// If a previous user has deleted the database without repopulating it, on startup we automatically repopulate it
		if(!database.databaseContainsData())
		{
			System.out.println("[SYSTEM]: Database is currently empty, attempting to initialize database...");
			InjectDatabase(database);
		}

		// Once startup is complete, run the console
        runConsole(database);

		System.out.println("--END OF PROCESSING--");
    }


    // ================================ CONSOLE ================================  //
    public static void runConsole(TransitDatabase db) {

		Scanner console = new Scanner(System.in);
		System.out.print("Welcome! Type h for help. ");
		System.out.print("db > ");
		String line = console.nextLine();
		String[] parts;

		// Console will run until the user quits
		while (line != null && !line.equals("q")) 
		{
			parts = line.split("\\s+");
            
            switch (parts[0])
            {
				case "help": // Help command
				case "hlp":
                case "h":
                    printHelp();
					break;

                case "w-dmd": // Demand by weekday
                    db.performanceByDayOfWeek();
					break;

				case "m-pass": // Monthy Passes
					db.monthlyPasses();
					break;

				case "y-pass": // Yearly Passes
					db.yearlyPasses();
					break;

				case "rnk-time": // Top 5 Busiest Boarding Hours
					if(parts.length >= 2)
					{
						db.topBoardingHours(parts[1]);
					}
					else
					{
						System.out.println("You must enter a route number or valid route color (e.g. 12 or BLUE)");
					}
					break;

				case "snw-late": // Snow-caused late stops
					try {
						if(parts.length >= 2)
						{
							db.lateFromSnowfall(parts[1]);
						}
						else
						{
							System.out.println("You must enter an amount of snowfall as a number");
						}
					} catch(Exception e)
					{
						System.out.println("The snowfall number must be a decimal number (e.g. 2.7)");
					}
					break;

				case "h-late": // High late routes
					try
					{
						db.getHighLateRoutes(parts[1]);
					} catch(Exception e)
					{
						System.out.println("You failed to input a fractional percentage number (e.g. 0.05)");
					}
					
					break;

				case "tp-deprt": // Top 10 alighting stops
					db.topAverageAlightings();
					break;
				
				case "tp-route":
				case "tp-routes": // Top 10 best preforming routes
					db.topPerformanceRoutes();
					break;

				case "y-tmp-late": // Yearly late stops based on temperature
					try
					{
						if(parts.length >= 3)
						{
							db.findTemperatureImpactByYear(parts[1], parts[2]);
						}
						else
						{
							System.out.println("""
								You failed to input a year and a temperature in the 
								following format: <year> <temperature>""");
						}
					} catch(Exception e)
					{
						System.out.println("You muster enter an integer for the year (e.g. 2024)" 
						+ " and a decimal number for the temperature (e.g. 12.3)");
					}
					break;

				case "tot-tmp-late": // Total late stops based on temperature
					try {
						if(parts.length >= 2)
						{
							db.findTotalTemperatureImpact(parts[1]);
						}
						else
						{
							System.out.println("You must enter a temperature");
						}
					} catch(Exception e)
					{
						System.out.println("The given temperature must be a decimal number (e.g. 6.4)");
					}
					break;

				case "kill-all": // Remove all data from the database
					db.purgeAllData();
					break;

				case "ld-data": // Insert all data into the database
					if(!db.databaseContainsData())
					{
						InjectDatabase(db);
					}	
					else
					{
						System.out.println("Database already exists, no need to repopulate it");
					}
					break;

				case "quit": // Alternative ways to exit the program
				case "exit":
					line = "q";
					break;
				
				default:
					System.out.println("Invalid command, use \'help\' or \'h\' to see a list of valid commands.");
					break;
            }

			// If the user has attempted to query an empty database, print warning message
			if(parts[0].equals("kill-all") && !db.databaseContainsData())
			{
				System.out.println("[WARNING]: Database is empty, all commands will result in no output," 
				+" repopulate the database using \'ld-data\'");
			}

			System.out.print("db > ");
			line = console.nextLine();
		}

		console.close();
	}

	// Help print command
    private static void printHelp() 
	{
		System.out.println("-------------------------------");
		System.out.println("--------Transit Database-------");
		System.out.println("COMMANDS:");
		System.out.println("\'h\' - Get help (what you're seeing now)");
		System.out.println("\'w-dmd\' - Get the demand for buses by the day type");
		System.out.println("\'m-pass\' - Return the number of pass-ups that occur during each month");
		System.out.println("\'y-pass\' - Return the number of pass-ups that occur during each year at the busiest hour");
		System.out.println("\'rnk-time <routeNumber>\' - Get the 3 busiest times for the given route (e.g. rnk-time 12)");
		System.out.println("\'snw-late <snowFall>\' - Return routes and the number of late stops when there was a given amount of snowfall in millimeters (e.g. snw-late 74.1)");
		System.out.println("\'h-late <percentage>\'  - Returns the list of routes with a proportion of late buses higher than the given decimal (eg. h-late 0.46)");
		System.out.println("\'tp-deprt\' - Returns the 10 stops with the highest passenger departures");
		System.out.println("\'tp-routes\' - Finds the 10 best buses in terms of how often they arrived on-time");
		System.out.println("\'tot-tmp-late <temperature>\' - Returns list of routes and number of late stops based on when the temperature was above the given input (e.g. tot-tmp-late 5.3)");
		System.out.println("\'y-tmp-late <year> <temperature>\' - Gets the rate buses were late during the given year with the given temperature (e.g. y-tmp-late 2024 7.7)");
		System.out.println("\'kill-all\' - Remove all data from the database");
		System.out.println("\'ld-data\' - Repopulate the database with data, if no data exists");
		System.out.println("");
		System.out.println("q - Exit the program");

		System.out.println("-------------------------------");
	}

	/**
     * Calls the program that cleans and injects data into the database to inject all our data into the database
     */
	public static void InjectDatabase(TransitDatabase db)
	{
		System.out.println("====== NOW LOADING DATABASE... Please wait (2-3 mins) ======");

		try
		{
			// Setup the process builder that'll run the python script
			ProcessBuilder builder = new ProcessBuilder("python", "CleanAndPopulate.py");

			// Start executing the python script which fills the database
			Process process = builder.start();

			int exitCode = process.waitFor();
			// process.waitFor returns 0 on successful completion of python file
			if(exitCode == 0) {
				System.out.println("=================================================");
				System.out.println("========= DATABASE SUCCESSFULLY LOADED (via python) ==========");
			} else {
				System.out.println("========= LOADING VIA PYTHON FAILED - EXIT CODE: " + exitCode + "=============");
				System.out.println("========= FALLING BACK TO JAVA LOAD ==========");
				loadCleaned(db);
			}

		}catch(IOException ioe) 
		{
			// Database injector was not found, print an error
			ioe.printStackTrace();
		} catch(InterruptedException ine)
		{
			// Program was interrupted, print an error
			ine.printStackTrace();
		}
	}


	public static void loadCleaned(TransitDatabase db)
	{
		try {
			db.populateFromCSV();

			System.out.println(
				"========= DATABASE SUCCESSFULLY LOADED (via java) =========="
			);

		} catch (Exception e) {
			System.err.println("JAVA DATABASE POPULATION FAILED");
			e.printStackTrace();
		}
	}
}


// ================================ DATABASE ================================  //
class TransitDatabase 
{
	private Connection connection;

	public TransitDatabase(String username, String password) 
	{
		try 
		{
			String url =
                "jdbc:sqlserver://uranium.cs.umanitoba.ca:1433;"
                + "database=cs3380;"
                + "user=" + username + ";"
                + "password="+ password +";"
                + "encrypt=false;"
                + "trustServerCertificate=false;"
                + "loginTimeout=30;";

			// create a connection to the database
			connection = DriverManager.getConnection(url);
		} catch (SQLException e) 
		{
			e.printStackTrace(System.out);
		} 
	}

	//Required to account for commas within strings (")
	private String[] parseCSVLine(String line) {
		ArrayList<String> values = new ArrayList<>();
		StringBuilder value = new StringBuilder();
		boolean insideQuotes = false;

		for (int i = 0; i < line.length(); i++) {
			char c = line.charAt(i);

			if (c == '"') {
				if (insideQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"'){
					value.append('"');
					i++;
				} else {
					insideQuotes = !insideQuotes;
				}
			} else if (c == ',' && !insideQuotes) {
				values.add(value.toString());
				value.setLength(0);
			} else {
				value.append(c);
			}
		}

		values.add(value.toString());

		return values.toArray(new String[0]);
	}

	private void insertCSV(String filename, String sql, int columnCount) throws SQLException, IOException {
		try (BufferedReader reader = new BufferedReader(
				new java.io.FileReader("./CleanedData/" + filename))) {

			//Skips header row
			reader.readLine();

			try (PreparedStatement statement = connection.prepareStatement(sql)) {
				String line;
				int rowNumber = 1;
				int batchCount = 0; 

				while ((line = reader.readLine()) != null) {
					rowNumber++;

					if (line.trim().isEmpty()) {
						continue;
					}

					String[] values = parseCSVLine(line);

					//Catch invalid number of values
					if (values.length != columnCount) {
						throw new IOException("Incorrect number of columns in " + filename);
					}

					for (int i = 0; i < values.length; i++) {
						String value = values[i].trim();

						if (value.isEmpty()) {
							statement.setNull(i + 1, java.sql.Types.VARCHAR);
						} else {
							statement.setString(i + 1, value);
						}
					}

					statement.addBatch();
					batchCount++;

					//Inserts 1000 at a time 
					if (batchCount == 1000) {
						statement.executeBatch();
						batchCount = 0;
					}
				}

				//Inserts any remaining rows
				if (batchCount > 0) {
					statement.executeBatch();
				}
			}
		}

		System.out.println("[JAVA]: Loaded " + filename);
	}

	public void populateRoute() throws SQLException, IOException {
		insertCSV("route.csv",
			"INSERT INTO Route (routeNumber, name, destination) VALUES (?, ?, ?)",
			3);
	}

	public void populateWeather() throws SQLException, IOException {
		insertCSV("weather.csv",
			"INSERT INTO Weather (weatherDate, meanTemperature, precipitationSum, rainSum, snowfallSum) VALUES (?, ?, ?, ?, ?)",
			5);
	}

	public void populateFullBus() throws SQLException, IOException {
		insertCSV("fullbus.csv",
			"INSERT INTO FullBus (passUpID, location, passUpType, date, time, routeNumber) VALUES (?, ?, ?, ?, ?, ?)",
			6);
	}

	public void populateOnTimePerformance() throws SQLException, IOException {
		insertCSV("performance.csv",
			"INSERT INTO OnTimePerformance (performanceID, dayType, date, lateStops, onTimeStops, earlyStops, routeNumber) VALUES (?, ?, ?, ?, ?, ?, ?)",
			7);
	}

	public void populateBoardings() throws SQLException, IOException {
		insertCSV("boardings.csv",
			"INSERT INTO Boardings (startDate, endDate, stopNumber, timeOfDay, averageBoardings, averageAlightings, routeNumber) VALUES (?, ?, ?, ?, ?, ?, ?)",
			7);
	}
	public void populateFromCSV() throws SQLException, IOException {
		if (connection == null) {
			throw new SQLException("Database connection is not available.");
		}

		boolean originalAutoCommit = connection.getAutoCommit();

		try {
			connection.setAutoCommit(false);

			//Delete all data first
			try (java.sql.Statement statement = connection.createStatement()) {
				statement.executeUpdate("DELETE FROM OnTimePerformance");
				statement.executeUpdate("DELETE FROM Boardings");
				statement.executeUpdate("DELETE FROM FullBus");
				statement.executeUpdate("DELETE FROM Route");
				statement.executeUpdate("DELETE FROM Weather");
			}

			connection.commit();

			//Populate tables
			populateRoute();
			populateWeather();
			populateFullBus();
			populateOnTimePerformance();
			populateBoardings();

			connection.commit();
		}
		catch (SQLException | IOException e) {
			connection.rollback();
			throw e;
		}
		finally {
			connection.setAutoCommit(originalAutoCommit);
		}
	}

	/**
     * Returns the demand for buses for each day of the week
     */
    public void performanceByDayOfWeek() {
		try {
			String sql = """
							SELECT dayType,
							SUM(o.LateStops) AS TotalLateStops,
							SUM(o.EarlyStops + o.OntimeStops + o.LateStops) AS TotalStops,
							ROUND(100*(1.0*SUM(o.LateStops) / SUM(o.EarlyStops + o.OntimeStops + o.LateStops)),2) AS AverageLatePercentage
							FROM OnTimePerformance o 
							GROUP BY o.dayType
							ORDER BY AverageLatePercentage DESC
							""";

			PreparedStatement statement = connection.prepareStatement(sql);
			ResultSet resultSet = statement.executeQuery();

			while(resultSet.next())
			{
				// Cast the percentage calculated by the SQL into a float and then format that float into a string
				String percentage = String.format("%.2f", Float.parseFloat(resultSet.getString("AverageLatePercentage")));

				System.out.println("DAY: " + resultSet.getString("dayType") + " -  LATE STOPS: " + resultSet.getString("TotalLateStops") + " - TOTAL STOPS: " + resultSet.getString("TotalStops") + " LATE PERCENTAGE: " + percentage + "%");
			}

		} catch(SQLException e)
		{
			e.printStackTrace();
		}
	}

	/**
     * Returns the list of months and the number of pass-ups that occur during that month
     */
	public void monthlyPasses()
	{
		try {
			String sql = """
							SELECT
								DATENAME(MONTH, fb.date) AS Month,
								COUNT(*) AS pass_ups
							FROM FullBus AS fb
							GROUP BY
								DATENAME(MONTH, fb.date),
								MONTH(fb.Date)
							ORDER BY MONTH(fb.Date);
							""";

			PreparedStatement statement = connection.prepareStatement(sql);
			ResultSet resultSet = statement.executeQuery();

			while(resultSet.next())
			{
				System.out.println("MONTH: " + resultSet.getString("Month") + " - TOTAL PASS-UPS: " + resultSet.getString("pass_ups"));
			}

		} catch(SQLException e)
		{
			e.printStackTrace();
		}
	}

	/**
     * Returns the list of pass-ups that occur during a given hour and year
     */
	public void yearlyPasses()
	{
		try {
			String sql = """
							SELECT
								DATEPART(hour, fb.time) AS hour,
								DATEPART(year, fb.date) AS year,
								COUNT(*) AS pass_ups
							FROM
								FullBus AS fb
							GROUP BY
								DATEPART(year, fb.date),
								DATEPART(hour, fb.time)
							ORDER BY
								DATEPART(year, fb.date),
								DATEPART(hour, fb.time)
							""";

			PreparedStatement statement = connection.prepareStatement(sql);
			ResultSet resultSet = statement.executeQuery();

			while(resultSet.next())
			{
				System.out.println("YEAR: " + resultSet.getString("year") + " HOUR: " + resultSet.getString("hour") + " - PASS-UPS: " 
					+ resultSet.getString("pass_ups"));
			}

		} catch(SQLException e)
		{
			e.printStackTrace();
		}
	}

	/**
     * Returns the top 3 busiest times to be using the bus for a given route
     *
     * @param routeNumber The route we're checking the busiest times for 
     */
	public void topBoardingHours(String routeNumber)
	{
		try {
			// int input = Integer.parseInt(routeNumber);

			String sql = """
							SELECT TOP 3
								b.timeofDay,
								ROUND(AVG(b.averageBoardings), 2) AS AverageBoardings,
								r.routeNumber
							FROM Boardings b
							JOIN Route r
								ON b.routeNumber = r.routeNumber
							WHERE r.routeNumber = ?
							GROUP BY r.routeNumber, b.timeofDay
							ORDER BY AverageBoardings DESC
							""";

			PreparedStatement statement = connection.prepareStatement(sql);
			statement.setString(1, routeNumber);
			ResultSet resultSet = statement.executeQuery();

			int rank = 1;

			while(resultSet.next())
			{
				// Get ride of the empty space attached to the timofDay attribute
				String time = resultSet.getString("timeofDay").strip();

				System.out.println("=========== RANK #" + rank + " TIME:" + time + " ===========");

				System.out.println("AVG.Boardings: " + resultSet.getString("AverageBoardings") + "\n");

				rank++;
			}

		} catch(SQLException e)
		{
			e.printStackTrace();
		}
	}

	/**
     * Returns the list of routes and the number of late stops that happened on that route when 
	 * the temperature was above the given threshold
     *
     * @param snowfall The minimum amount of snowfall that occured during the late stops
     */
	public void lateFromSnowfall(String snowfall)
	{
		try {
			float input = Float.parseFloat(snowfall);

			String sql = """
							SELECT
								r.routeNumber,
								SUM(o.lateStops) AS TotalLateStops,
								SUM(o.earlyStops + o.ontimeStops + o.lateStops) AS TotalStops,
								ROUND(1.0*SUM(o.lateStops) / (1.0*SUM(o.earlyStops + o.ontimeStops + o.lateStops)), 2) AS AverageLateRate
							FROM OnTimePerformance o
							JOIN Route r
								ON o.routeNumber = r.routeNumber
							JOIN Weather w
								ON o.date = w.weatherDate
							WHERE w.snowfallSum > ?
							GROUP BY r.routeNumber
							ORDER BY AverageLateRate DESC
							""";

			PreparedStatement statement = connection.prepareStatement(sql);
			statement.setFloat(1, input);
			ResultSet resultSet = statement.executeQuery();

			while(resultSet.next())
			{
				// Get rid of empty space attached to the routeNumber
				String routeNumber = resultSet.getString("routeNumber").strip();

				// Convert AverageLateRate into a percentage value, then a string
				String percentage = String.format("%.0f", 100*Float.parseFloat(resultSet.getString("AverageLateRate")));

				System.out.println("ROUTE: " + routeNumber + "\tTOTAL STOPS: " + resultSet.getString("TotalStops") 
				+ "\tLATE STOPS: " + resultSet.getString("TotalLateStops") + " \tLATE RATE: " + percentage + "%");
			}

		} catch(SQLException e)
		{
			e.printStackTrace();
		}
	}

	/**
     * Returns the list of routes with a high proportion of late buses where the (late/total) ratio is 
	 * greater than the given percentage
	 * 
	 * @param rate The minimum late ratio we use to filter the query
     */
	public void getHighLateRoutes(String rate)
	{
		try {
			float lateRatio = Float.parseFloat(rate);

			String sql = """
							SELECT
								r.routeNumber,
								SUM(o.lateStops) AS TotalLateStops,
								SUM(o.earlyStops + o.ontimeStops + o.lateStops) AS TotalStops,
								ROUND(SUM(o.lateStops) / (1.0*SUM(o.earlyStops + o.ontimeStops + o.lateStops)), 2) AS AverageLateRate
							FROM OnTimePerformance o
							JOIN Route r
								ON o.routeNumber = r.routeNumber
							GROUP BY
								r.routeNumber
							HAVING
								(SUM(o.LateStops) / (1.0*SUM(o.EarlyStops + o.OntimeStops + o.LateStops))) > ?
							ORDER BY AverageLateRate DESC
							""";

			PreparedStatement statement = connection.prepareStatement(sql);
			statement.setFloat(1, lateRatio);
			ResultSet resultSet = statement.executeQuery();

			while(resultSet.next())
			{
				String routeNumber = resultSet.getString("routeNumber").strip();

				String percentage = String.format("%.0f", 100*Float.parseFloat(resultSet.getString("AverageLateRate")));

				System.out.println("ROUTE: " + routeNumber + "\tTOTAL STOPS: " + resultSet.getString("TotalStops") 
				+ "\tLATE STOPS: " + resultSet.getString("TotalLateStops") + "\tAVG.LATE_STOPS: " + percentage);
			}

		} catch(SQLException e)
		{
			e.printStackTrace();
		}
	}

	/**
     * Returns the top 10 stops with the most amount of people getting off the bus
     */
	public void topAverageAlightings()
	{
		try {
			String sql = """
							SELECT TOP 10
								stopNumber,
								ROUND(AVG(averageAlightings), 2) AS AverageAlightings
							FROM Boardings
							GROUP BY stopNumber
							ORDER BY AverageAlightings DESC
							""";

			PreparedStatement statement = connection.prepareStatement(sql);
			ResultSet resultSet = statement.executeQuery();

			int rank = 1;

			while(resultSet.next())
			{
				System.out.println("=========== RANK #" + rank + ": STOP #" + resultSet.getString("stopNumber") + " ===========");
				System.out.println("AVG.ALIGHTINGS: " + resultSet.getString("AverageAlightings") + "\n");

				rank++;
			}

		} catch(SQLException e)
		{
			e.printStackTrace();
		}
	}

	/**
     * Returns the top 10 best preforming routes in terms of the percentage of times buses were on-time
     */
	public void topPerformanceRoutes()
	{
		try {
			String sql = """
							SELECT TOP 10
								r.routeNumber,
								r.name,
								r.destination,
								SUM(o.earlyStops) AS TotalEarly,
								SUM(o.ontimeStops) AS TotalOnTime,
								SUM(o.lateStops) AS TotalLate,
								SUM(o.earlyStops + o.ontimeStops + o.lateStops) AS TotalStops,
								ROUND(100.0 * SUM(o.ontimeStops) / SUM(o.earlyStops + o.ontimeStops + o.lateStops), 2) AS OntimePercentage
							FROM OnTimePerformance o
							JOIN Route r
								ON o.routeNumber = r.routeNumber
							GROUP BY
								r.routeNumber,
								r.name,
								r.destination
							ORDER BY OntimePercentage DESC
							""";

			PreparedStatement statement = connection.prepareStatement(sql);
			ResultSet resultSet = statement.executeQuery();

			int rank = 1;

			while(resultSet.next())
			{
				String routeNumber = resultSet.getString("routeNumber").strip();
				String routeName = resultSet.getString("name").strip();
				String destination = resultSet.getString("destination").strip();

				System.out.println("=========== RANK #" + rank + ": " + routeName + " (" + routeNumber + ") ===========");

				System.out.println("DESTINATION: " + destination + "\nTOTAL STOPS: " + resultSet.getString("TotalStops") 
				+ "\nEARLY STOPS: " + resultSet.getString("TotalEarly") + "\nLATE STOPS: " + resultSet.getString("TotalLate") 
				+ "\nTOTAL ON-TIME: " + resultSet.getString("TotalOnTime") + "\n");

				rank++;
			}

		} catch(SQLException e)
		{
			e.printStackTrace();
		}
	}

	/**
     * Returns the list of routes and the percentage of times buses were late on those routes based on when
	 * the temperature was above the given threshold and the year was the given year
     *
	 * @param year The year we filter the late stops by
     * @param temp The minimum temperate we filter the on-time percentage by
     */
	public void findTemperatureImpactByYear(String year, String temp)
	{
		try {
			int yearInput = Integer.parseInt(year);
			float temperature = Float.parseFloat(temp);

			String sql = """
						SELECT
							r.name,
							AVG(w.meanTemperature) AS MeanTemperature,
							ROUND(100.0 * SUM(o.ontimeStops) / SUM(o.earlyStops + o.ontimeStops +
							o.lateStops), 2) AS OnTimePercentage
						FROM OnTimePerformance o
						JOIN Weather w ON o.Date = w.weatherDate 
						JOIN Route r ON o.RouteNumber = r.routeNumber
						WHERE YEAR(o.date) = ? AND w.meanTemperature > ?
						GROUP BY r.name
						ORDER BY OnTimePercentage DESC
							""";

			PreparedStatement statement = connection.prepareStatement(sql);
			statement.setInt(1, yearInput);
			statement.setFloat(2, temperature);
			ResultSet resultSet = statement.executeQuery();

			while(resultSet.next())
			{
				String routeName = resultSet.getString("name").strip();

				String onTimePercentage = String.format("%.2f", Float.parseFloat(resultSet.getString("OnTimePercentage")));

				String meanTemperature = String.format("%.2f", Float.parseFloat(resultSet.getString("MeanTemperature")));

				System.out.println("=================== ROUTE: " + routeName + " ===================");

				System.out.println("AVG.TEMPERATURE: " + meanTemperature + "°C" + "\nPERCENTAGE ON-TIME: " + onTimePercentage + "%");
			}

		} catch(SQLException e)
		{
			e.printStackTrace();
		}
	}

	/**
     * Returns the list of routes and the number of late stops that happened on that route when 
	 * the temperature was above the given threshold
     *
     * @param temp The maximum temperature we filter by that impact the number of late stops
     */
	public void findTotalTemperatureImpact(String temp)
	{
		try {
			float temperature = Float.parseFloat(temp);

			String sql = """
							SELECT
								o.routeNumber, 
								SUM(o.lateStops) as TotalLateStops
							FROM OnTimePerformance o
							JOIN Weather w
							ON w.weatherDate = o.date
							WHERE w.meanTemperature > ?
							GROUP BY o.routeNumber
							ORDER BY TotalLateStops DESC
							""";

			PreparedStatement statement = connection.prepareStatement(sql);
			statement.setFloat(1, temperature);
			ResultSet resultSet = statement.executeQuery();

			while(resultSet.next())
			{
				System.out.println("ROUTE: " + resultSet.getString("routeNumber") + " LATE STOPS: " 
				+ resultSet.getString("TotalLateStops"));
			}

		} catch(SQLException e)
		{
			e.printStackTrace();
		}
	}

	/**
     * Removes all data from the database inside a transaction, should be executed with caution
     */
	public void purgeAllData() 
	{
		try {

			String[] deleteSQL = {"DELETE FROM OnTimePerformance;", "DELETE FROM Boardings;",
			 "DELETE FROM FullBus;", "DELETE FROM Route;", "DELETE FROM Weather;"};
			
			connection.setAutoCommit(false); // Set-up the transaction

			// Execute each delete statement
			for(int i = 0; i < deleteSQL.length; i++)
			{
				PreparedStatement statement = connection.prepareStatement(deleteSQL[i]);
				statement.executeUpdate();
			}

			// Commit the changes
			connection.commit();

		} catch(SQLException e)
		{
			e.printStackTrace();

			try {
				// If something went wrong, attempt to rollback the changes
				connection.rollback();
			} catch(SQLException e2)
			{
				// Rollback has failed, print error
				e2.printStackTrace();
			}
		} finally {
			try {
				// Attempt to close the transaction
				connection.setAutoCommit(true);

			} catch (SQLException e3) 
			{
				// Something went wrong with closing the transaction, print error
				e3.printStackTrace();
			}
		}
	}

	public boolean databaseContainsData()
	{
		boolean out = false;

		try {
			String sql = """
							SELECT * FROM Route;
							""";

			PreparedStatement statement = connection.prepareStatement(sql);
			ResultSet resultSet = statement.executeQuery();

			if(resultSet.next())
			{
				out = true;
			}

		} catch(SQLException e)
		{
			e.printStackTrace();
		}

		return out;
	}
}
