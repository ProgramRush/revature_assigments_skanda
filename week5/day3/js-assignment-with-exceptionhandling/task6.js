// Task 6: Reverse a String
function reverseString(str) {
  if (typeof str !== "string") {
    throw new TypeError("The input must be a string.");
  }

  let reversed = "";
  for (let i = str.length - 1; i >= 0; i--) {
    reversed += str[i];
  }
  return reversed;
}

try {
  console.log(reverseString("hello")); // olleh
} catch (error) {
  console.error("Unable to reverse the string:", error.message);
}
