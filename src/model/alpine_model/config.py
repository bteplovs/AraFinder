DEFAULT_INPUT_SEQ_LEN = 168
OPSET_VERSION = 17

ALL_COLUMNS = [
'site','dt','temp','dew_point','pressure','humidity','clouds_all','rain_1h','snow_1h','elevation_m',
'temp_ma3h','temp_ma6h','temp_ma24h','temp_ewm',
'dew_point_ma3h','dew_point_ma6h','dew_point_ma24h','dew_point_ewm',
'pressure_ma3h','pressure_ma6h','pressure_ma24h','pressure_ewm',
'humidity_ma3h','humidity_ma6h','humidity_ma24h','humidity_ewm',
'wind_speed_ma3h','wind_speed_ma6h','wind_speed_ma24h','wind_speed_ewm',
'rain_1h_ma3h','rain_1h_ma6h','rain_1h_ma24h','rain_1h_ewm',
'snow_1h_ma3h','snow_1h_ma6h','snow_1h_ma24h','snow_1h_ewm',
'hour_sin','hour_cos','month_sin','month_cos',
'lat_sin','lat_cos','lon_sin','lon_cos',
'dew_point_spread','wind_u','wind_v','heat_index_proxy'
]

TARGETS = ['temp','wind_u','wind_v','wind_speed','rain_prob','rain_log1p','snow_prob','snow_log1p']

FEATURE_COLS = [
'temp','dew_point','pressure','humidity','clouds_all','rain_1h','snow_1h','elevation_m','wind_u','wind_v','heat_index_proxy',
'temp_ma3h','temp_ma6h','temp_ma24h','temp_ewm',
'dew_point_ma3h','dew_point_ma6h','dew_point_ma24h','dew_point_ewm',
'pressure_ma3h','pressure_ma6h','pressure_ma24h','pressure_ewm',
'humidity_ma3h','humidity_ma6h','humidity_ma24h','humidity_ewm',
'wind_speed_ma3h','wind_speed_ma6h','wind_speed_ma24h','wind_speed_ewm',
'rain_1h_ma3h','rain_1h_ma6h','rain_1h_ma24h','rain_1h_ewm',
'snow_1h_ma3h','snow_1h_ma6h','snow_1h_ma24h','snow_1h_ewm',
'hour_sin','hour_cos','month_sin','month_cos','lat_sin','lat_cos','lon_sin','lon_cos',
'dew_point_spread'
]

NO_SCALE_COLS = set(['hour_sin','hour_cos','month_sin','month_cos','lat_sin','lat_cos','lon_sin','lon_cos','site'])
