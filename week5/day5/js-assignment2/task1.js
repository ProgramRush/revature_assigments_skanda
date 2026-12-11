// Task 1: JSON Round Trip
const product = {
  id: 101,
  name: "Notebook",
  price: 120,
  inStock: true,
  tags: ["stationery", "paper"],
  createdOn: new Date(),
  discount: undefined,
  getLabel() {
    return `${this.name} - Rs.${this.price}`;
  }
};

// Object -> JSON string
const jsonString = JSON.stringify(product);
console.log("JSON string:", jsonString);

// JSON string -> object
const parsed = JSON.parse(jsonString);
console.log("Parsed object:", parsed);

/*
  What happened?
  - getLabel(): functions are not a JSON data type, so JSON.stringify()
    skips them. The parsed object has no getLabel().
  - discount: its value is undefined, which JSON cannot represent, so the
    property is left out of the string entirely.
  - createdOn: a Date is converted to an ISO text string by its toJSON()
    method (e.g. "2026-12-11T10:00:00.000Z"). JSON has no date type, so
    JSON.parse() gives back a plain string, not a Date object.
    Use new Date(parsed.createdOn) to rebuild the Date.
*/
console.log("getLabel after parse:", parsed.getLabel);         // undefined
console.log("createdOn type after parse:", typeof parsed.createdOn); // string
