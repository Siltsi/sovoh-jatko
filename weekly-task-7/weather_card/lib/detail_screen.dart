import 'package:material_ui/material_ui.dart';
import 'package:weather_card/weather.dart';

class DetailsScreen extends StatelessWidget {
  final LocalCurrentWeather weather;

  const DetailsScreen({super.key, required this.weather});

  Widget detailRow(
    BuildContext context,
    IconData icon,
    Color color,
    String title,
    String value,
  ) {
    return Padding(
      padding: const EdgeInsets.symmetric(vertical: 10),
      child: Row(
        children: [
          Icon(icon, color: color, size: 30),
          const SizedBox(width: 8),
          Expanded(
            child: Text(title, style: Theme.of(context).textTheme.bodyLarge),
          ),
          Text(value, style: Theme.of(context).textTheme.bodyLarge),
        ],
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text(
          'Weather Details',
          style: TextStyle(fontWeight: FontWeight.bold, color: Colors.white),
        ),
        centerTitle: true,
        backgroundColor: Theme.of(context).colorScheme.primary,
      ),
      body: SingleChildScrollView(
        padding: const EdgeInsets.all(20),
        child: Center(
          child: ConstrainedBox(
            constraints: const BoxConstraints(maxWidth: 600),
            child: Card(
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
                    detailRow(
                      context,
                      Icons.thermostat,
                      Colors.red,
                      'Temperature',
                      '${weather.temperature.toStringAsFixed(1)} °C',
                    ),
                    const SizedBox(height: 4),
                    detailRow(
                      context,
                      Icons.air,
                      Colors.grey,
                      'Wind Speed',
                      '${weather.windSpeed} m/s',
                    ),
                    const SizedBox(height: 4),
                    Row(
                      children: [
                        Container(
                          width: 30,
                          height: 30,
                          decoration: BoxDecoration(
                            color: Colors.blue.shade100,
                            shape: BoxShape.circle,
                            border: Border.all(
                              color: Colors.blue.shade200,
                              width: 2,
                            ),
                          ),
                          child: Image.network(
                            'https://openweathermap.org/img/wn/${weather.icon}@4x.png',
                            width: 30,
                            height: 30,
                            fit: BoxFit.contain,
                            errorBuilder: (context, error, stackTrace) {
                              return const Icon(
                                Icons.cloud_off,
                                size: 24,
                                color: Colors.blueGrey,
                              );
                            },
                          ),
                        ),
                        const SizedBox(width: 8),
                        Expanded(
                          child: Text(
                            'Condition: ${weather.description}',
                            style: Theme.of(context).textTheme.bodyLarge,
                          ),
                        ),
                      ],
                    ),
                    const Divider(height: 30),
                    detailRow(
                      context,
                      Icons.device_thermostat,
                      Colors.deepOrange,
                      'Feels like',
                      '${weather.feelsLike.toStringAsFixed(1)} °C',
                    ),
                    detailRow(
                      context,
                      Icons.water_drop,
                      Colors.blue,
                      'Humidity',
                      '${weather.humidity}%',
                    ),
                    detailRow(
                      context,
                      Icons.speed,
                      Colors.blueGrey,
                      'Pressure',
                      '${weather.pressure} hPa',
                    ),
                    detailRow(
                      context,
                      Icons.visibility,
                      Colors.teal,
                      'Visibility',
                      '${(weather.visibility / 1000).toStringAsFixed(1)} km',
                    ),
                  ],
                ),
              ),
            ),
          ),
        ),
      ),
    );
  }
}
