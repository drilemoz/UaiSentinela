part of 'trip_planning_screen.dart';

extension _TripWeatherWidgets on _TripPlanningScreenState {
  String _formatTripDate(DateTime date) =>
      '${date.day.toString().padLeft(2, '0')}/'
      '${date.month.toString().padLeft(2, '0')}/${date.year}';

  Widget _weatherDayLine(int dayNumber, PlannedBikeTrip trip) {
    TripWeatherDayForecast? forecast;
    for (final value in trip.weatherDays) {
      if (value.day == dayNumber) {
        forecast = value;
        break;
      }
    }
    if (forecast == null) {
      return const Text('Clima: sem previsão para esta etapa.',
          style: TextStyle(fontSize: 12));
    }
    final hour = forecast.estimatedAt.toLocal();
    final checked = forecast.updatedAt.toLocal();
    final currentTime = DateTime.now();
    final stale = currentTime.difference(forecast.updatedAt) >
        const Duration(hours: 6) ||
        forecast.estimatedAt.isBefore(currentTime.subtract(const Duration(hours: 1)));
    String display(double? value, String unit, {int digits = 0}) => value == null
        ? 'indisponível' : '${value.toStringAsFixed(digits)}$unit';
    final risky = (forecast.rainProbabilityPercent ?? 0) >= 60 ||
        (forecast.precipitationMm ?? 0) >= 5 ||
        (forecast.windGustKmh ?? 0) >= 40 ||
        (forecast.weatherCode ?? 0) >= 95;
    return Column(crossAxisAlignment: CrossAxisAlignment.start, children: [
      Text('Clima previsto ~${_formatTripDate(hour)} '
          '${BikeTripDaySchedule.formatMinute(hour.hour * 60 + hour.minute)}'
          '${stale ? ' · dados antigos' : ''}',
          style: const TextStyle(fontWeight: FontWeight.w600)),
      Text('Chuva: ${display(forecast.rainProbabilityPercent, '%')} · '
          'precipitação na hora: ${display(forecast.precipitationMm, ' mm', digits: 1)} · '
          'vento: ${display(forecast.windSpeedKmh, ' km/h')} · '
          'rajadas: ${display(forecast.windGustKmh, ' km/h')} · '
          'temperatura: ${display(forecast.temperatureC, ' °C')}'),
      if (risky)
        const Text('Atenção: chuva, vento ou trovoada potencialmente adversos. '
            'Não substitui avisos oficiais.', style: TextStyle(fontSize: 12)),
      Text('Open-Meteo.com · consultado em ${_formatTripDate(checked)} '
          '${BikeTripDaySchedule.formatMinute(checked.hour * 60 + checked.minute)}. '
          'Previsão pontual, não cobre toda a etapa.',
          style: Theme.of(context).textTheme.bodySmall),
    ]);
  }
}
