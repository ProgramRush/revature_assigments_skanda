// Task 8: Count Vowels
function countVowels(str) {
  if (typeof str !== "string") {
    throw new TypeError("The input must be a string.");
  }

  const vowels = "aeiou";
  let count = 0;
  for (const ch of str.toLowerCase()) {
    if (vowels.includes(ch)) count++;
  }
  return count;
}

try {
  console.log("Vowels in 'Hello World':", countVowels("Hello World")); // 3
} catch (error) {
  console.error("Unable to count vowels:", error.message);
}
