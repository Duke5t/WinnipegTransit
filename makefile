
build: COMP3380DB.class

COMP3380DB.class: COMP3380DB.java
	javac COMP3380DB.java

run: COMP3380DB.class
	java -cp .:mssql-jdbc-11.2.0.jre11.jar COMP3380DB

clean:
	rm SQLServerDemo.class
