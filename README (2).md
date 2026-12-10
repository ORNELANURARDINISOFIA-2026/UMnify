UMnify - University Malaya Event Management System

1. Organiser Registration Code



To create an organiser account, enter the following access code during organiser registration:



UMNIFY-ORG-2026



This code is required to register as an organiser.



2. Technologies Used



\* Java

\* JavaFX

\* Maven

\* Ollama (Local AI Assistant)

\* Local text-file storage



3. Data Storage



UMnify stores application data locally in the data folder using text files.



The data files include:



\* users.txt – Stores student and organiser account information.

\* events.txt – Stores event information.

\* applications.txt – Stores student event applications.

\* preferences.txt – Stores SmartMatch preferences.

\* application.txt – Stores additional application data.



The application uses local text files for data persistence.



4. Project Structure



UMnify/

│

├── src/

│   └── main/

│       ├── java/       - Java source code

│       └── resources/  - Application resources

│

├── data/               - Local text-file data

│

├── pom.xml             - Maven configuration

├── nbactions.xml       - NetBeans actions configuration

└── README.md           - Project documentation



5\. How to Run the Application



Requirements



\* JDK 25

\* Apache NetBeans IDE

\* Maven

\* Ollama installed and configured for AI features



Running Instructions



1\. Install JDK 25.

2\. Install Apache NetBeans IDE.

3\. Open NetBeans and select File → Open Project.

4\. Select the UMnify project folder.

5\. Allow Maven to load the project dependencies.

6\. Right-click the project and select Clean and Build.

7\. Run the application using the JavaFX Maven plugin.



AI Assistant



Ollama must be installed and configured on the computer for the local AI Assistant features to work.



Other application features can be accessed without using the AI Assistant.



6. Notes



\* UMnify uses local text files for data storage.

\* Application data is stored in the data folder.

\* The organiser access code is required during organiser registration.

\* Ollama is required for local AI functionality.

