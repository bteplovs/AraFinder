# AraFinder
## COURSE-25-Team2
An app for exploring and planning outdoorsy trips around the country you love, Aotearoa New Zealand!

### Authors
user5, user1, Bodgans, user2, user4

### Setup
First clone the repository. How you do this depends on how you authenticate with eng-git (most people use https).
HTTPS:
```
git clone https://git.git/repo/here
```
SSH:
```
git clone git@git.git/repo/here
```
Then you can open the `arafinder-project-name` folder in IntelliJ. You can also use the IntelliJ UI to clone and open the repository in one step.
When opening the project again in the future make sure to run `git pull`

### Building, Running and Testing
To run AraFinder run `./gradlew run`.
To test AraFinder run `./gradlew test`.
To build AraFinder run `./gradlew jar`. The jar will be located in `build/libs` named `arafinder-project-name-1.0-SNAPSHOT.jar` for verison `1.0-SNAPSHOT`. This is a fat jar that contains all the dependencies and can run standalone. Not the jar is specific to the platform you build it on, so Linux built jars won't work on Windows and vice versa. 

### Acknowledgments
COURSE Teaching Team

### License
TBD
