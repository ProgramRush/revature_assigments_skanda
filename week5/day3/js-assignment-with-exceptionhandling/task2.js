// Task 2: Even or Odd
try {
  const num = 17;

  if (!Number.isFinite(num)) {
    throw new TypeError("The value must be a finite number.");
  }

  if (num % 2 === 0) {
    console.log(num + " is Even");
  } else {
    console.log(num + " is Odd");
  }
} catch (error) {
  console.error("Unable to determine whether the number is even or odd:", error.message);
}
