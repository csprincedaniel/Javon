# Javon Programming Language

**Java semantics with Python syntax**

Javon is a programming language that combines the robust type system and object-oriented features of Java with the clean, readable syntax of Python. Write Java-like code without the verbosity!

## Overview

Javon bridges the gap between Java's powerful features and Python's elegant syntax. You get:

- Java's strong typing system
- Object-oriented programming with classes and inheritance
- Python-style indentation instead of curly braces
- Clean, readable code without semicolons
- Familiar Java libraries and concepts

## Installation & Usage

Make the interpreter executable and run your Javon programs:

```bash
chmod +x bob.sh
./bob.sh your_program.javon
```

### Test Scripts

Check out the `test_scripts/` folder for example programs and test cases! These scripts demonstrate various Javon features and can help you get started:

```bash
# Run any test script
./bob.sh test_scripts/hello_world.javon
./bob.sh test_scripts/classes_example.javon
./bob.sh test_scripts/inheritance_demo.javon
```

The test scripts are great for learning Javon syntax and seeing the language in action.

DISCLAIMER.:
So far, What Javon does NOT support (based on the transpiler):

Classes and inheritance
Explicit type declarations like List<String>
Dictionary/Map literals with {}
Method definitions with return types
Exception handling (try/except)

These will be added in the near future. for now just read the test_scripts folder.
1-5 Beginner Scripts
6-10 Intermediate
11-15 Advanced
im_test Using import statements.

Feel free to ignore everything else in the README.

## Language Features

### Classes and Objects
```javon
class Person:
    private String name
    private int age
    
    def __init__(self, String name, int age):
        self.name = name
        self.age = age
    
    def getName(self) -> String:
        return self.name
    
    def greet(self):
        print(f"Hello, I'm {self.name} and I'm {self.age} years old")

# Create an instance
person = Person("Alice", 30)
person.greet()
```

### Inheritance
```javon
class Student(Person):
    private String major
    
    def __init__(self, String name, int age, String major):
        super().__init__(name, age)
        self.major = major
    
    def study(self):
        print(f"{self.getName()} is studying {self.major}")
```

### Methods and Functions
```javon
def calculateArea(double radius) -> double:
    return Math.PI * radius * radius

def main():
    area = calculateArea(5.0)
    print(f"Area: {area}")

if __name__ == "__main__":
    main()
```

### Control Flow
```javon
# If statements
if x > 10:
    print("x is greater than 10")
elif x == 10:
    print("x equals 10")
else:
    print("x is less than 10")

# Loops
for i in range(10):
    print(i)

while condition:
    # do something
    pass

# Enhanced for loop (like Java's for-each)
for item in collection:
    print(item)
```

### Data Types
Javon supports all Java primitive types with Python-style usage:

```javon
# Primitives
int number = 42
double pi = 3.14159
boolean isTrue = True
String message = "Hello, Javon!"

# Collections
List<String> names = ["Alice", "Bob", "Charlie"]
Map<String, Integer> ages = {"Alice": 25, "Bob": 30}

# Arrays
int[] numbers = [1, 2, 3, 4, 5]
```

### Exception Handling
```javon
try:
    result = riskyOperation()
except IOException as e:
    print(f"IO Error: {e.getMessage()}")
except Exception as e:
    print(f"General error: {e}")
finally:
    cleanup()
```

## Key Differences from Java

| Feature | Java | Javon |
|---------|------|-------|
| Braces | `{ }` | Indentation |
| Semicolons | Required | Optional |
| Method definition | `public int method() { }` | `def method(self) -> int:` |
| String formatting | `String.format()` | f-strings `f"Hello {name}"` |
| Boolean literals | `true/false` | `True/False` |
| Constructor | Same as class name | `__init__` |

## Example Program

Here's a complete Javon program demonstrating key features:

```javon
import java.util.*

class Calculator:
    def add(self, double a, double b) -> double:
        return a + b
    
    def divide(self, double a, double b) -> double:
        if b == 0:
            raise ArithmeticException("Division by zero!")
        return a / b

def main():
    calc = Calculator()
    
    try:
        result = calc.divide(10.0, 2.0)
        print(f"10 / 2 = {result}")
        
        # This will throw an exception
        result = calc.divide(10.0, 0.0)
    except ArithmeticException as e:
        print(f"Error: {e.getMessage()}")

if __name__ == "__main__":
    main()
```

## File Extensions

Javon source files use the `.javon` extension by convention, though the interpreter also accepts `.bob` for backward compatibility.

## Roadmap

- [ ] Package system
- [ ] Generics support
- [ ] Lambda expressions with Python syntax
- [ ] Decorators
- [ ] List comprehensions
- [ ] Better IDE integration

## Contributing

Contributions are welcome! Please feel free to submit issues, feature requests, or pull requests.

## License

[Specify your license here]

---

**Javon: Because life's too short for curly braces!**