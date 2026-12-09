// Task 1: Calculate Simple Interest
try {
  const principal = 10000;
  const rate = 5;
  const time = 3;

  if (![principal, rate, time].every(Number.isFinite) || principal < 0 || time < 0) {
    throw new RangeError("Principal and time must be non-negative, and all values must be finite numbers.");
  }

  const SI = (principal * rate * time) / 100;
  const totalAmount = principal + SI;

  console.log("Simple Interest: " + SI);
  console.log("Total Amount: " + totalAmount);
} catch (error) {
  console.error("Unable to calculate simple interest:", error.message);
}
