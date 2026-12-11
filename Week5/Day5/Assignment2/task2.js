// Valid or Invalid JSON

function isValidJSON(text) {
    try {
        JSON.parse(text);
        console.log(`Valid JSON: ${text}`)
        return true;
    } catch (e) {
        console.log(`Invalid JSON: ${text}`);
        return false;
    }
}

let string1 = '{"name": "Asha", "age": 25}';
isValidJSON(string1);

// string2 is an invalid JSON as it switches the use of single quotes and double quotes for keys and values and string definition
let string2 = "{'name': 'Asha'}";
isValidJSON(string2);
let string2Valid = '{"name": "Asha"}';
isValidJSON(string2Valid);

// string3 is an invalid JSON as it has a trailing comma
let string3 = '{"name": "Asha", "age": 25,}';
isValidJSON(string3);
let string3Valid = '{"name": "Asha", "age": 25}';
isValidJSON(string3Valid);

let string4 = '[1, 2, 3]';
isValidJSON(string4);

// string5 is an invalid JSON as the key is not enclosed in double quotes
let string5 = '{name: "Asha"}';
isValidJSON(string5);
let string5Valid = '{"name": "Asha"}';
isValidJSON(string5Valid);