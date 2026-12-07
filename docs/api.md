# API

The app exposes no API. It calls one external endpoint:

`GET https://api.open-meteo.com/v1/forecast?latitude=12.9&longitude=77.6&current=temperature_2m,weather_code&daily=temperature_2m_max,temperature_2m_min&timezone=auto&forecast_days=1`

- No key, no auth. Location is rounded to 0.1° (about 10 km) before it's sent.
- 8 s connect and read timeouts. Any non-200 answer, timeout or bad JSON → tile shows "Can't load weather" (or keeps the last good value).
