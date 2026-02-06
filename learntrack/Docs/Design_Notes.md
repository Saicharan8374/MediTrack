-Why ArrayList instead of Array?
ArrayList is dynamic in size and allows easy addition and removal of elements.
Arrays have fixed size, which is not suitable for this application.

-Use of Static Members
The IdGenerator class uses static variables and methods to generate unique IDs.
Static members are shared across the application and do not require object creation.

-Use of Inheritance
Person is a base class containing common fields.
Student extends Person to reuse fields and behavior.
This reduces code duplication and improves maintainability.

-Separation of Concerns
- Entity classes store data
- Service classes contain business logic
- Main class handles user interaction
