import 'package:material_ui/material_ui.dart';

void main() {
  runApp(const WeatherApp());
}

class WeatherApp extends StatelessWidget {
  const WeatherApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      debugShowCheckedModeBanner: false,
      title: 'Weather Card',
      theme: ThemeData(
        colorScheme: ColorScheme.fromSeed(seedColor: Colors.blue),
        useMaterial3: true,
      ),
      home: const WeatherScreen(title: 'Weather'),
    );
  }
}

class WeatherScreen extends StatefulWidget {
  const WeatherScreen({super.key, required this.title});

  final String title;

  @override
  State<WeatherScreen> createState() => _WeatherScreenState();
}

class _WeatherScreenState extends State<WeatherScreen> {
  final TextEditingController _cityController = TextEditingController();

  String _city = 'Tampere';
  bool _isCelsius = true;

  @override
  void dispose() {
    _cityController.dispose();
    super.dispose();
  }

  void _searchCity() {
    final input = _cityController.text.trim();
    if (input.isEmpty) return;
    setState(() {
      _city = input;
    });
    _cityController.clear();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: Text(
          widget.title,
          style: const TextStyle(
            fontWeight: FontWeight.bold,
            color: Colors.white,
          ),
        ),
        centerTitle: true,
        backgroundColor: Theme.of(context).colorScheme.primary,
      ),
      body: SingleChildScrollView(
        padding: const EdgeInsets.all(20),
        child: Center(
          child: Column(
            children: [
              const Icon(
                Icons.cloud_circle_rounded,
                size: 100,
                color: Colors.blue,
              ),

              const SizedBox(height: 20),

              TextField(
                controller: _cityController,
                decoration: const InputDecoration(
                  labelText: 'City name',
                  hintText: 'Example: Tampere',
                  prefixIcon: Icon(Icons.location_pin),
                  border: OutlineInputBorder(),
                ),
                onSubmitted: (_) => _searchCity(),
              ),

              const SizedBox(height: 12),

              SizedBox(
                width: double.infinity,
                child: FilledButton.icon(
                  onPressed: _searchCity,
                  icon: const Icon(Icons.search),
                  label: const Text('Search'),
                ),
              ),

              const SizedBox(height: 24),

              ConstrainedBox(
                constraints: const BoxConstraints(maxWidth: 600),
                child: WeatherCard(
                  city: _city,
                  isCelsius: _isCelsius,
                  onToggleTemperatureUnit: () {
                    setState(() {
                      _isCelsius = !_isCelsius;
                    });
                  },
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}

class WeatherCard extends StatelessWidget {
  final String city;
  final bool isCelsius;
  final VoidCallback onToggleTemperatureUnit;

  const WeatherCard({
    super.key,
    required this.city,
    required this.isCelsius,
    required this.onToggleTemperatureUnit,
  });

  @override
  Widget build(BuildContext context) {
    const temperatureCelsius = -2;
    final temperature = isCelsius
        ? '$temperatureCelsius°C'
        : '${(temperatureCelsius * 9 / 5 + 32).toStringAsFixed(1)}°F';

    return Card(
      elevation: 4,
      child: Padding(
        padding: const EdgeInsets.all(20),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            Text(city, style: Theme.of(context).textTheme.headlineMedium),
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
                  'Wind Speed: 5 m/s',
                  style: Theme.of(context).textTheme.bodyLarge,
                ),
              ],
            ),
            const SizedBox(height: 4),
            Row(
              children: [
                const Icon(Icons.snowing, color: Colors.grey, size: 30),
                const SizedBox(width: 8),
                Text(
                  'Condition: Snowing',
                  style: Theme.of(context).textTheme.bodyLarge,
                ),
              ],
            ),
          ],
        ),
      ),
    );
  }
}
