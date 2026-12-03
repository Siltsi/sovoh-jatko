import 'package:weather_card/weather.dart';
import 'package:http/http.dart' as http;

import 'dart:convert';

const String apiKey = String.fromEnvironment('OPENWEATHER_API_KEY');

class WeatherApi {
  Future<LocalCurrentWeather> fetchWeather(String city) async {
    if (apiKey.isEmpty) {
      throw Exception('API key is missing.');
    }

    final geoUri = Uri.https('api.openweathermap.org', '/geo/1.0/direct', {
      'q': '$city,FI',
      'limit': '5',
      'appid': apiKey,
    });

    final geoResponse = await http.get(geoUri);

    if (geoResponse.statusCode != 200) {
      throw Exception('Could not find city.');
    }

    final locations = jsonDecode(geoResponse.body) as List<dynamic>;

    if (locations.isEmpty) {
      throw Exception('City not found.');
    }

    final location = locations.firstWhere((item) {
      final name = (item['name'] as String).toLowerCase();

      return name == city.toLowerCase();
    }, orElse: () => locations.first) as Map<String, dynamic>;

    final lat = location['lat'] as num;
    final lon = location['lon'] as num;

    final weatherUri = Uri.https(
      'api.openweathermap.org',
      '/data/2.5/weather',
      {
        'lat': lat.toString(),
        'lon': lon.toString(),
        'appid': apiKey,
        'units': 'metric',
        'lang': 'fi',
      },
    );

    final weatherResponse = await http.get(weatherUri);

    if (weatherResponse.statusCode != 200) {
      throw Exception('Could not fetch weather.');
    }

    final json = jsonDecode(weatherResponse.body) as Map<String, dynamic>;

    final weather = LocalCurrentWeather.fromJson(json);

    return LocalCurrentWeather(
      city: city,
      temperature: weather.temperature,
      feelsLike: weather.feelsLike,
      windSpeed: weather.windSpeed,
      humidity: weather.humidity,
      pressure: weather.pressure,
      visibility: weather.visibility,
      description: weather.description,
      icon: weather.icon,
    );
  }
}
