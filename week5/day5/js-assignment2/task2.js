// Task 2: Valid or Invalid JSON?
function isValidJSON(text) {
  try {
    JSON.parse(text);
    return true;
  } catch (error) {
    // Print why the text is not valid JSON
    console.log("  Error:", error.message);
    return false;
  }
}

const tests = [
  '{"name": "Asha", "age": 25}', // valid
  "{'name': 'Asha'}",            // INVALID: JSON strings must use double quotes, not single quotes
  '{"name": "Asha", "age": 25,}',// INVALID: trailing commas are not allowed
  '[1, 2, 3]',                   // valid (an array is valid JSON)
  '{name: "Asha"}'               // INVALID: object keys must be strings in double quotes
];

for (const t of tests) {
  console.log("Testing:", t);
  console.log("  Valid?", isValidJSON(t));
}
