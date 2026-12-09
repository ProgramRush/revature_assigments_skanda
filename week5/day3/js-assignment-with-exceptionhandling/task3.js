// Task 3: Largest of Three Numbers
try {
  const a = 25, b = 78, c = 42;
  let largest;

  if (![a, b, c].every(Number.isFinite)) {
    throw new TypeError("All values must be finite numbers.");
  }

  if (a >= b && a >= c) {
    largest = a;
  } else if (b >= a && b >= c) {
    largest = b;
  } else {
    largest = c;
  }

  console.log("The largest number is:", largest);
} catch (error) {
  console.error("Unable to find the largest number:", error.message);
}
