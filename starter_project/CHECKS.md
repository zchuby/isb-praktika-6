# Результаты проверок

Ниже вывод `run_selfcheck.sh` без изменений: сборка, `SelfCheck`, потом `OwnChecks`.

Что подтверждает каждая группа проверок в `OwnChecks`:

- корректное типовое значение: `120000;true;LOW;false` – FAST_TRACK, `120000;false;LOW;false` – STANDARD;
- нижняя граница: сумма `0` допустима, маршрут STANDARD; сумма `-1` – контролируемая ошибка;
- верхняя граница: порог варианта включается: `624999;true;LOW;false` – FAST_TRACK, `625000;true;LOW;false` и `625001;false;LOW;false` – FINANCE_REVIEW; границы из задания 499999, 500000 и 500001 при пороге 625 000 все дают STANDARD;
- пустое или отсутствующее значение: пустая строка, пустое поле `urgent` и строка из трёх полей – сообщение об ошибке;
- значение неверного формата: сумма `abc`, флаг `yes`, риск `CRITICAL` – сообщение с именем поля;
- повтор или конфликт данных: совпадают несколько правил сразу, выигрывает самое строгое: `700000;true;HIGH;true` – SECURITY_REVIEW, `700000;true;HIGH;false` – DIRECTOR_REVIEW, `700000;true;LOW;false` – FINANCE_REVIEW; лишнее пятое поле – ошибка.

Таблица решений (17 сочетаний) идёт в выводе отдельным блоком.

```
PASS
--- sample.csv
PASS 1: 120000;true;LOW;false -> FAST_TRACK
PASS 2: 500000;false;LOW;false -> STANDARD
PASS 3: 10000;true;HIGH;false -> DIRECTOR_REVIEW
PASS 4: 10000;true;LOW;true -> SECURITY_REVIEW
--- таблица решений
PASS 1: 120000;false;LOW;false -> STANDARD
PASS 2: 120000;true;LOW;false -> FAST_TRACK
PASS 3: 625000;false;LOW;false -> FINANCE_REVIEW
PASS 4: 624999;true;LOW;false -> FAST_TRACK
PASS 5: 625000;true;LOW;false -> FINANCE_REVIEW
PASS 6: 10000;false;HIGH;false -> DIRECTOR_REVIEW
PASS 7: 700000;true;HIGH;false -> DIRECTOR_REVIEW
PASS 8: 10000;true;LOW;true -> SECURITY_REVIEW
PASS 9: 700000;true;HIGH;true -> SECURITY_REVIEW
PASS 10: 700000;true;LOW;false -> FINANCE_REVIEW
PASS 11: 625001;false;LOW;false -> FINANCE_REVIEW
PASS 12: 0;false;LOW;false -> STANDARD
PASS 13: 624999;false;LOW;false -> STANDARD
PASS 14: 499999;false;LOW;false -> STANDARD
PASS 15: 500000;false;LOW;false -> STANDARD
PASS 16: 500001;false;LOW;false -> STANDARD
PASS 17: 120000;false;MEDIUM;false -> STANDARD
--- ошибочные заявки
PASS 1: (пустая строка)
     Заявка некорректна: строка пустая, нужно 4 поля
PASS 2: 120000;;LOW;false
     Заявка некорректна: поле urgent пустое
PASS 3: 120000;true;LOW
     Заявка некорректна: нужно 4 поля, получено 3
PASS 4: abc;true;LOW;false
     Заявка некорректна: поле amount: "abc" не целое число
PASS 5: 120000;yes;LOW;false
     Заявка некорректна: поле urgent: ожидается true или false, получено "yes"
PASS 6: 120000;true;CRITICAL;false
     Заявка некорректна: поле risk: ожидается LOW, MEDIUM или HIGH, получено "CRITICAL"
PASS 7: 120000;true;LOW;false;extra
     Заявка некорректна: нужно 4 поля, получено 5
PASS 8: -1;false;LOW;false
     Заявка некорректна: поле amount: сумма не может быть отрицательной
OWN CHECKS: всё пройдено
```
