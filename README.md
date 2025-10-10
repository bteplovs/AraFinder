# AraFinder

## Current Version - v2.0

## COURSE-25-Team2
AraFinder is the perfect app for exploring and planning outdoorsy trips around the country you love, Aotearoa New Zealand! 

The main purpose of AraFinder is to provide an easy to use, helpful and cultural enriched platform for outdoor exploration
and trip planning. 

AraFinders features includes:

* Customized trip planning functionality with the ability to create, replace, update and delete trips.
* Detailed weather data over 3 hour intervals for up to 5 days in advance for any point in New Zealand, as well as our own alpine weather forecasting model
that provides the user with hourly weather data for up to 2 days in advance.
* Advanced filtering for walking routes, campsites and huts.
* Functionality for uploading personal datasets with validation.
* Kaupapa Maori (bi-cultural content) exclusive to each walking route, campsite and hut with the ability to add more bi-cultural content
* Interactive map feature that allows the user to visualise trails, huts and campsites.

The culmination of these features sets us apart from other similiar products on the market, particularly when it 
comes to uploading validated datasets and having bi-cultural content specific to walking routes, campsites and huts.


### Authors
user5, user1, Bodgans, user2, user4


### API References

OpenWeatherMap API - https://openweathermap.org/ - Provides weather forecasts, history and history data for model inference 
in a fast and elegant way

OpenTopoData API - www.opentopodata.org/ - Provides elevation data for a given latitude and longitude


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
"API_KEY=" followed by the api key acquired. An Alternate Method is to go to terminal and type:

```
export API_KEY=Your_API_Key
```

### Product Version
This is product version 2.0, our final product. The use cases implemented in this version (referred from the 
AraFinder project document) is being able to Upload Cultural Content, loading saved data, importing external data,
creating a trip, viewing trip details, editing a trip, deleting a trip, exporting a pdf of trip details, viewing weather details 
and viewing loaded data. 

## The Most Valuable Features Include:
* Data filtering methods on the explore page. This is because it allows our end users and stakeholders to filter through
extensive data and allow them to retrieve walking routes, campsites and routes personalised to them.
* Weather details for each track. This is a crucial feature that allows advanced trampers and hikers (one of our key stakeholder),
to plan their trips based on weather details. This includes our alpine weather model.
* Trip related functionality (create, view, delete and edit a trip) - The number of user flows that allow user to create 
highly customised trips is one of the impressive parts of our product and is highly curtailed towards our stakeholders.


## Ara Finder Alpine Weather Model:

The purpose of training an in-house model is to provide one of our two primary stakeholders, hikers and trampers, with
a more precise and alpine-based model. As many of New Zealand's most attractive hikes are in our mountains we felt that implementing
this feature would provide significant value to our users and their safety.

The advantage our model is that unlike New Zealand based weather services such as MetService
we provide hourly intervals in an alpine context. This precision is crucial in alpine environments as variability in mountain weather significantly
increases and so does danger. By training our model on pure alpine data that represents all alpine environments throughout New Zealand, it is more suited to predicting
the inherent variability and therefore gives the user a better forecast.


### High-Level Summary:

After extensive research we felt that training a temporal convolutional network (TCN) was best given the context of our app.
This is because of its ability to find patterns in time-based data whilst being compatible with ONNX which we are going to use
to export it to our Java based app.

### The model has been being trained in Python, using: 

* numpy 
* pandas
* torch
* matplotlib 
* ONNX 
* tqdm 

### Data:

The raw training data for this model was sourced using OpenWeatherMap's History Data. Five sites were chosen to represent New Zealand's alpine climate
and its diversity. These sites were Mt Ruapehu, Franz Josef, Mt Cook Basin, Arthur's Pass and the Fiordland's. Ten years of consecutive data from each site was retrieved from each site (1/1/2014 - 31/12/24.)
The raw data had the following schema:

`dt`, `dt_iso`, `time_zone`, `city_name`, `lat`, `lon`, `temp`, `vis`, `dew_point`, `feels_like`, `temp_min`, `temp_max`, `pressure`, `sea_level`, `grnd_level`, `humidity`, `wind_speed`, `wind_deg`, `wind_gust`, `rain_1h`, `rain_3h`, `snow_1h`, `snow3h`, `clouds_all`, `weather_id`, `weather_main`, `weather_description`, `weather_icon`


The data was appended to one master csv which ran through all data from a site, and then the next, and so on.

### Feature Engineering:

To turn the raw data into a dataset that was optimised for a TCN to learn, we added a bunch of derived features.
These included the standard numerical data provided by the raw dataset but in addition to this all numerical parameters
have 3, 6 and 24 hour moving averages AND the fixed parameters (lon, lat, elevation) have been cyclically encoded. All parameters were
casual to prevent data leakage.

The data the model was trained on had the following schema:

`site`, `dt`, `temp`, `dew_point`, `pressure`, `humidity`, `clouds_all`, `rain_1h`, `snow_1h`, `elevation_m`, `temp_ma3h`, `temp_ma6h`, `temp_ma24h`, `temp_ewm`, `dew_point_ma3h`, `dew_point_ma6h`, `dew_point_ma24h`, `dew_point_ewm`, `pressure_ma3h`, `pressure_ma6h`, `pressure_ma24h`, `pressure_ewm`, `humidity_ma3h`, `humidity_ma6h`, `humidity_ma24h`, `humidity_ewm`, `wind_speed_ma3h`, `wind_speed_ma6h`, `wind_speed_ma24h`, `wind_speed_ewm`, `rain_1h_ma3h`, `rain_1h_ma6h`, `rain_1h_ma24h`, `rain_1h_ewm`, `snow_1h_ma3h`, `snow_1h_ma6h`, `snow_1h_ma24h`, `snow_1h_ewm`, `hour_sin`, `hour_cos`, `month_sin`, `month_cos`, `lat_sin`, `lat_cos`, `lon_sin`, `lon_cos`, `dew_point_spread`, `wind_u`, `wind_v`, `heat_index_proxy`

The model was trained to predict the following horizons every hour for 48 hours from time called these horizons were:

`temp`, `wind_u`, `wind_v`, `wind_speed`, `rain_logit`, `rain_log1p`, `snow_logit`, `snow_log1p` 

### Training:

It took two attempts to train this model to a state we were happy with. The first, unsuccessful training attempt was cursed with
overfitting. After epoch 1 - which delivered solid benchmarks - training loss tended to drop quickly whilst validation lost went up.
suggesting that the model was overfitting to the training data. In addition to this the rain and snow metrics increased notably with each epoch.
This is because we were setting up the model directly which given the nature of rain and snow which can often be 0, barely anything,
or lots makes learning directly hard. To mitigate this initial issues we initially just dropped the learning rate thinking this would solve it,
however it didn't, so we decided to start again. After more research we decided to change a few of the training parameters around, notably we increased the strides from 1 (not skipping data), to 2
as well as dropping the learning rate significantly. Training was stopped after 11 epochs where we saw no more gains in our aggregated loss function which you can see in Figure 1.

<div align="center">
  <img src="images/loss.png" width="450" alt="Aggregated Loss Function to Evaluate Training Progress"><br>
  <small><b>Figure 1.</b> Aggregated Loss Function to Evaluate Training Progress</small>
</div>

### Results:

Overall the validation metrics suggested the model was at or better than industry standard. We measured inidividual paramater quality
using the Brier Score for classification metrics such as rain_logit and snow_logit and for regression metrics such as temp and wind_speed, 
the mean absolute error (MAE). These scores were computed on validation data that the model had not seen before. 

For reference industry standard weather models have rain Brier scores in these time buckets (1-6hr, 7-24hr, 25-48hr) that 
sit between 0.05-0.012, 0.10-0.16 and 0.14-0.22 respectively. Looking at Figure 2 we are within these benchmarks.

<div align="center">
  <img src="images/rain_brier.png" width="450" alt="Rain Brier Scores"><br>
  <small><b>Figure 2.</b> Rain Brier Scores for Model Validation</small>
</div>

Regarding the mean absolute error of temperature, industry standard for these time buckets are 0.6-1.0, 0.8-1.5, 1.1-2.5. 
Looking at Figure 3 we see that after training our model's temperature MAE sit at 0.1, 0.25 and 0.32. These results are 
considerably under industry standard.

<div align="center">
  <img src="images/temp_mae.png" width="450" alt="Temperature MAE"><br>
  <small><b>Figure 3.</b> Temperature MAE for Model Validation</small>
</div>

To summarise, we believe we have trained a solid alpine weather forecasting model that provides our users with precise and 
frequent data, adding significant value to AraFinder.

### Pre-Loaded Kaupapa Maori

There is pre-loaded Kaupapa Maori for Hooker Valley Track, Tongariro River Trail and Peak Hill Route which can be found just to the west of Christchurch in the Map view.

### Building, Running and Testing`
To run AraFinder run `./gradlew run`.
To test AraFinder run `./gradlew test`.
To cucumber test AraFunder run `./gradlew cucumber`.
To build AraFinder run `./gradlew jar`. The jar will be located in `build/libs` named `arafinder-project-name-2.0-SNAPSHOT.jar` for version `2.0-SNAPSHOT`. This is a fat jar that contains all the dependencies and can run standalone. Not the jar is specific to the platform you build it on, so Linux built jars won't work on Windows and vice versa.

To train the model run ` PYTHONPATH=src python -u -m cli.train --csv data/weather_model_input.csv --epochs 1 --batch 8 --progress`
Note that you will need to set the path of `weather_model_input.csv` and that using the `parse_args()` function allows you to 
change training variables however defaults are set to reasonable values

### Acknowledgments
COURSE Teaching Team

