import 'package:material_ui/material_ui.dart';
import 'package:weather_card/weather.dart';
import 'package:weather_card/detail_screen.dart';

class WeatherCard extends StatelessWidget {
  final LocalCurrentWeather weather;
  final bool isCelsius;
  final VoidCallback onToggleTemperatureUnit;

  const WeatherCard({
    super.key,
    required this.weather,
    required this.isCelsius,
    required this.onToggleTemperatureUnit,
  });

  @override
  Widget build(BuildContext context) {
    final temperature = isCelsius
        ? '${weather.temperature.toStringAsFixed(1)}°C'
        : '${(weather.temperature * 9 / 5 + 32).toStringAsFixed(1)}°F';
    return Card(
      elevation: 4,
      child: Padding(
        padding: const EdgeInsets.all(20),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            Text(
              weather.city,
              style: Theme.of(context).textTheme.headlineMedium,
            ),
            const SizedBox(height: 8),
            Row(
              children: [
                const Icon(Icons.thermostat, color: Colors.red, size: 30),
                const SizedBox(width: 8),
                Text(
                  'Temperature: $temperature',
                  style: Theme.of(context).textTheme.bodyLarge,
                ),
                const SizedBox(width: 16),
                FilledButton.icon(
                  onPressed: onToggleTemperatureUnit,
                  label: Text(isCelsius ? 'Show °F' : 'Show °C'),
                ),
              ],
            ),
            const SizedBox(height: 4),
            Row(
              children: [
                const Icon(Icons.wind_power, color: Colors.grey, size: 30),
                const SizedBox(width: 8),
                Text(
                  'Wind Speed: ${weather.windSpeed} m/s',
                  style: Theme.of(context).textTheme.bodyLarge,
                ),
              ],
            ),
            const SizedBox(height: 4),
            Row(
              children: [
                Center(
                  child: Container(
                    width: 30,
                    height: 30,
                    decoration: BoxDecoration(
                      color: Colors.blue.shade100,
                      shape: BoxShape.circle,
                      border: Border.all(color: Colors.blue.shade200, width: 2),
                    ),
                    child: Image.network(
                      'https://openweathermap.org/img/wn/${weather.icon}@4x.png',
                      width: 30,
                      height: 30,
                      fit: BoxFit.contain,
                      errorBuilder: (context, error, stackTrace) {
                        return const Icon(
                          Icons.cloud_off,
                          size: 30,
                          color: Colors.blueGrey,
                        );
                      },
                    ),
                  ),
                ),
                const SizedBox(width: 8),
                Text(
                  'Condition: ${weather.description}',
                  style: Theme.of(context).textTheme.bodyLarge,
                ),
              ],
            ),
            const SizedBox(height: 20),

            FilledButton.icon(
              onPressed: () {
                Navigator.push(
                  context,
                  MaterialPageRoute(
                    builder: (context) => DetailsScreen(weather: weather),
                  ),
                );
              },
              icon: const Icon(Icons.info_outline),
              label: const Text('View Details'),
            ),
          ],
        ),
      ),
    );
  }
}
