import 'package:material_ui/material_ui.dart';
import 'package:weather_card/weather.dart';
import 'package:weather_card/weather_api.dart';
import 'package:weather_card/weather_card.dart';
import 'package:weather_card/open_website.dart';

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

  bool _isCelsius = true;

  final WeatherApi _weatherApi = WeatherApi();

  LocalCurrentWeather? _localCurrentWeather;

  bool _isLoading = false;
  String? _errorMessage;

  @override
  void initState() {
    super.initState();
    _loadWeather('Tampere');
  }

  @override
  void dispose() {
    _cityController.dispose();
    super.dispose();
  }

  Future<void> _searchCity() async {
    final input = _cityController.text.trim();

    if (input.isEmpty) return;

    await _loadWeather(input);
    _cityController.clear();
  }

  Future<void> _loadWeather(String city) async {
    setState(() {
      _isLoading = true;
      _errorMessage = null;
    });

    try {
      final result = await _weatherApi.fetchWeather(city);

      if (!mounted) return;

      setState(() {
        _localCurrentWeather = result;
        _isLoading = false;
      });
    } catch (e) {
      if (!mounted) return;

      setState(() {
        _errorMessage = e.toString();
        _isLoading = false;
      });
    }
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

              if (_isLoading)
                const Padding(
                  padding: EdgeInsets.all(30),
                  child: CircularProgressIndicator(),
                )
              else if (_errorMessage != null)
                Card(
                  color: Colors.red.shade50,
                  child: Padding(
                    padding: const EdgeInsets.all(16),
                    child: Text(
                      'Error: $_errorMessage',
                      style: const TextStyle(color: Colors.red),
                    ),
                  ),
                )
              else if (_localCurrentWeather != null)
                ConstrainedBox(
                  constraints: const BoxConstraints(maxWidth: 600),
                  child: WeatherCard(
                    weather: _localCurrentWeather!,
                    isCelsius: _isCelsius,
                    onToggleTemperatureUnit: () {
                      setState(() {
                        _isCelsius = !_isCelsius;
                      });
                    },
                  ),
                ),

              const SizedBox(height: 12),

              FilledButton.icon(
                onPressed: () async {
                  try {
                    await openWeatherWebsite();
                  } catch (e) {
                    if (!context.mounted) return;

                    ScaffoldMessenger.of(context).showSnackBar(
                      const SnackBar(
                        content: Text('Website could not be opened'),
                      ),
                    );
                  }
                },
                icon: const Icon(Icons.open_in_browser),
                label: const Text('Open Weather Website'),
              ),
            ],
          ),
        ),
      ),
    );
  }
}
