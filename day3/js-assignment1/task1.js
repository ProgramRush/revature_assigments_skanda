// Task 1: Calculate Simple Interest
const principal = 10000;
const rate = 5;
const time = 3;


const SI = (principal * rate * time) / 100;
const totalAmount = principal + SI;

console.log("Simple Interest: " + SI);
console.log("Total Amount: " + totalAmount);
