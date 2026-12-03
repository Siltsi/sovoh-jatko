import 'package:url_launcher/url_launcher.dart';

Future<void> openWeatherWebsite() async {
  final uri = Uri.parse('https://openweathermap.org');

  final launched = await launchUrl(uri);

  if (!launched) {
    throw Exception('Could not launch $uri');
  }
}
