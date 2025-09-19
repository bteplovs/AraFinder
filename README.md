# AraFinder 

## Current Version - v1.0

## COURSE-25-Team2
AraFinder is the perfect app for exploring and planning outdoorsy trips around the country you love, Aotearoa New Zealand! 

The main purpose of AraFinder is to provide an easy to use, helpful and cultural enriched platform for outdoor exploration
and trip planning. 

AraFinders features includes:

* Customized trip planning functionality with the ability to create, replace, update and delete trips.
* Detailed weather data for up to 5 days in advance for all regions in New Zealand.
* Advanced filtering for walking routes, campsites and huts.
* Functionality for uploading personal datasets with validation.
* Kaupapa Maori (bi-cultural content) exclusive to each walking route, campsite and hut with the ability to add more bi-cultural content
* Interactive map feature

The culmination of these features sets us apart from other similiar products on the market, particularly when it 
comes to uploading validated datasets and having bi-cultural content specific to walking routes, campsites and huts.


### Authors
user5, user1, Bodgans, user2, user4


### API References

OpenWeatherMap API - https://openweathermap.org/ - Provides weather forecasts, nowcasts and history in a fast and elegant way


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
Then you can open the `arafinder-project-name` folder in IntelliJ. You can also use the IntelliJ UI to clone and open the repository in one step
by clicking 'file' at the top of the window, clicking 'new', 'project from version control', pasting the link in the 'url'
text field and clicking clone.
When opening the project again in the future make sure to run `git pull`

To ensure that the Weather data loads, an api key is required. First, go to OpenWeatherMap and acquire a free access
api key by signing up with a free account and navigating to the "API keys" tab. From here, go to IntelliJ, locate & click the 
Run/Debug configuration at the top of the page, go to 'edit configurations' and in the Environment Variables text field, write 
"API_KEY=" followed by the api key acquired. An Alternate Method is to go to terminal and type 'export API_KEY=Your_API_Key'.

### Product Version
This is product version 1.0, the minimum viable product. The use cases implemented in this version (referred from the 
AraFinder project document) is being able to Upload Cultural Content, loading saved data, importing external data,
creating a trip, viewing trip details, editing a trip, deleting a trip, exporting a pdf of trip details, viewing weather details 
and viewing loaded data. 

Features were are most proud of include:  
* Data filtering methods on the explore page. This is because it allows our end users and stakeholders to filter through
extensive data and allow them to retrieve walking routes, campsites and routes personalised to them.
* Weather details for each track. This is a crucial feature that allows advanced trampers and hikers (one of our key stakeholder),
to plan their trips based on weather details.  
* Trip related functionality (create, view, delete and edit a trip) - The number of user flows that allow user to create 
highly customised trips is one of the impressive parts of our product and is highly curtailed towards our stakeholders.

Requirements not implemented in this feature include the AI weather model, proper UI styling, comprehensive map filters & UI, generated graphs
and editing data. 


### Building, Running and Testing
To run AraFinder run `./gradlew run`.
To test AraFinder run `./gradlew test`.
To build AraFinder run `./gradlew jar`. The jar will be located in `build/libs` named `arafinder-project-name-1.0-SNAPSHOT.jar` for verison `1.0-SNAPSHOT`. This is a fat jar that contains all the dependencies and can run standalone. Not the jar is specific to the platform you build it on, so Linux built jars won't work on Windows and vice versa. 

### Acknowledgments
COURSE Teaching Team

