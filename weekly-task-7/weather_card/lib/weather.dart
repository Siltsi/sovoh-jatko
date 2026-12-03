class LocalCurrentWeather {
  final String city;
  final double temperature;
  final double feelsLike;
  final double windSpeed;
  final int humidity;
  final int pressure;
  final int visibility;
  final String description;
  final String icon;

  LocalCurrentWeather({
    required this.city,
    required this.temperature,
    required this.feelsLike,
    required this.windSpeed,
    required this.humidity,
    required this.pressure,
    required this.visibility,
    required this.description,
    required this.icon,
  });

  factory LocalCurrentWeather.fromJson(Map<String, dynamic> json) {
    return LocalCurrentWeather(
      city: json['name'] as String,
      temperature: (json['main']['temp'] as num).toDouble(),
      feelsLike: (json['main']['feels_like'] as num).toDouble(),
      windSpeed: (json['wind']['speed'] as num).toDouble(),
      humidity: json['main']['humidity'] as int,
      pressure: json['main']['pressure'] as int,
      visibility: json['visibility'] as int,
      description: json['weather'][0]['description'] as String,
      icon: json['weather'][0]['icon'] as String,
    );
  }
}
