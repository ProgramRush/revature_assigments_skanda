// Task 3: Largest of Three Numbers
const a = 25, b = 78, c = 42;
let largest;

if (a >= b && a >= c) {
  largest = a;
} else if (b >= a && b >= c) {
  largest = b;
} else {
  largest = c;
}

console.log("The largest number is:", largest);
