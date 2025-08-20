# Logging

We are using Log4j for this project.

Current log outlets:
- console

## Log Levels

We group different categories of log messages into layers. These are listed below in descending order (highest severity first):

| Level | Description                                                                                                        |
|-------|--------------------------------------------------------------------------------------------------------------------|
| FATAL | Serious error that has major consequences such as complete application crash                                       |
| ERROR | Error with consequences for the state of the application, after this some aspect is likely not to work as expected |
| WARN  | An unexpected event that could indicate a problem, but no real harm was done                                       |
| INFO  | A basic message detailing routine information about the application                                                |
| DEBUG | Similar to Info but in this case more specifically to development                                                  |

## Configuring the Logger
To make changes to the logger configuration, [src/main/resources/log4j2.properties](../src/main/resources/log4j2.properties).

### Change the log level
To change the log level, set the following properties to the **lowest** severity you want to be visible:
```properties
# Filter specific to console log messages
appender.console.filter.threshold.level=INFO

# Highest level filter for all log messages coming into the logger
rootLogger.level=INFO
```
For example if you want to see DEBUG statements set the properties above to `DEBUG`.

