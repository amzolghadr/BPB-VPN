import 'package:bpb/ui/chip_menu.dart';
import 'package:bpb/ui/tv_navigation.dart';
import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  testWidgets('Back dismisses only the TV menu before leaving the page', (tester) async {
    String? selected;
    await tester.pumpWidget(MaterialApp(
      builder: (context, child) => TvNavigation(child: child!),
      home: const Scaffold(body: Text('Home')),
    ));
    Navigator.of(tester.element(find.text('Home'))).push(MaterialPageRoute<void>(
      builder: (_) => Scaffold(
        body: ChipMenu<String>(
          values: const ['One', 'Two'],
          selected: 'One',
          label: (value) => value,
          onSelected: (value) => selected = value,
        ),
      ),
    ));
    await tester.pumpAndSettle();
    final anchor = Focus.of(tester.element(find.text('One')));
    anchor.requestFocus();
    await tester.pumpAndSettle();
    await tester.sendKeyEvent(LogicalKeyboardKey.enter);
    await tester.pumpAndSettle();
    expect(find.text('Two'), findsOneWidget);
    await tester.binding.handlePopRoute();
    await tester.pumpAndSettle();
    expect(find.text('Two'), findsNothing);
    expect(find.text('One'), findsOneWidget);
    expect(selected, isNull);
    expect(anchor.hasFocus, isTrue);
    await tester.binding.handlePopRoute();
    await tester.pumpAndSettle();
    expect(find.text('Home'), findsOneWidget);
  });

  testWidgets('remote opens a chip, changes the value and returns focus', (tester) async {
    String? selected;
    await tester.pumpWidget(MaterialApp(
      builder: (context, child) => TvNavigation(child: child!),
      home: Scaffold(
        body: Center(
          child: ChipMenu<String>(
            values: const ['One', 'Two', 'Three'],
            selected: 'Two',
            label: (value) => value,
            onSelected: (value) => selected = value,
          ),
        ),
      ),
    ));
    final anchor = Focus.of(tester.element(find.text('Two')));
    anchor.requestFocus();
    await tester.pumpAndSettle();
    for (final key in [LogicalKeyboardKey.enter, LogicalKeyboardKey.arrowDown, LogicalKeyboardKey.enter]) {
      await tester.sendKeyEvent(key);
      await tester.pumpAndSettle();
    }
    expect(selected, 'Three');
    expect(anchor.hasFocus, isTrue);
    expect(Navigator.of(anchor.context!).canPop(), isFalse);
  });
}
