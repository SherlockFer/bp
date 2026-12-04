# Blood Pressure Chart Classification

The blood-pressure chart uses:

- **Y axis:** systolic pressure (top number)
- **X axis:** diastolic pressure (bottom number)

The category is determined by the **highest-severity indicator** from either axis. The two readings must not be averaged.

## Severity rules

The category is `HIGH` if:

- systolic is 140 or above, or
- diastolic is 90 or above.

The category is `PRE_HIGH` if neither reading is high, but:

- systolic is from 120 to 139, or
- diastolic is from 80 to 89.

The category is `IDEAL` if neither reading is high or pre-high, but:

- systolic is from 90 to 119, or
- diastolic is from 60 to 79.

The category is `LOW` only if neither reading has a higher severity than low.

## Examples

- Y = 150, X = 85: **High Blood Pressure** because systolic 150 is high even though diastolic 85 is pre-high.
- Y = 95, X = 100: **High Blood Pressure** because diastolic 100 is high even though systolic 95 is ideal.
- Y = 125, X = 75: **Pre-High Blood Pressure** because systolic 125 is pre-high.
- Y = 100, X = 55: **Ideal Blood Pressure** because systolic 100 is ideal and takes precedence over a low diastolic reading.
