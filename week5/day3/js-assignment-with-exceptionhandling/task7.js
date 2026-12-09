// Task 7: Array Operations
try {
  const numbers = [12, 5, 8, 21, 3];

  if (!Array.isArray(numbers) || numbers.length === 0 || !numbers.every(Number.isFinite)) {
    throw new TypeError("Numbers must be a non-empty array of finite numbers.");
  }

  // Sum of all elements
  let sum = 0;
  for (const n of numbers) {
    sum += n;
  }

  // Largest element
  let largest = numbers[0];
  for (const n of numbers) {
    if (n > largest) largest = n;
  }

  // New array with only even numbers
  const evens = numbers.filter(n => n % 2 === 0);

  console.log("Sum:", sum);
  console.log("Largest:", largest);
  console.log("Even numbers:", evens);
} catch (error) {
  console.error("Unable to process the array:", error.message);
}
