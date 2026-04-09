FROM eclipse-temurin:17-jdk

# Set the working directory inside the container
WORKDIR /app

# Copy all the project files into the container
COPY . .

# Compile the Java Server (using the MySQL driver in the lib folder)
RUN javac -cp "lib/mysql-connector-java-8.0.28.jar" src/PuneMetroServer.java

# Expose port 8080 since that's what PuneMetroServer uses
EXPOSE 8080

# Command to run the Server. 
# Note: In Linux (Docker), the classpath separator is ':' instead of ';'
CMD ["java", "-cp", "src:lib/mysql-connector-java-8.0.28.jar", "PuneMetroServer"]
