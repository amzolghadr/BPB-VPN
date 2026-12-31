import 'package:bpb/ui/chip_menu.dart';
import 'package:bpb/ui/tv_navigation.dart';
import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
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
  });
}
