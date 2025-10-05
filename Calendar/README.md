​​//**_CHANGES_**:
- Aded GUI controller to manage the GUI. The old controllers were used to execute text-based commands.
- Added GUIView using JFrame so that it displays all the data from th emodel and forwards user actions to the controller
- Added gui mode for the main method because we need to support the new mode, which is GUI, to launch
- 
  **_HOW TO RUN THE PROGRAM_**:
`- call main with either "--mode headless" or "--mode interactive"
- type in the commands below for desired output
- type "break" to end the program
- Makes sure dates without time are formatted like YYYY-MM-DD
- Dates with time should be formatted like YYYY-MM-DDThh::mm



**_COMMANDS THAT WORK_**:
create calendar --name <calName> --timezone area/location
- Creates a new calendar with a unique name and timezone (IANA Time Zone Database format)
- Invalid if calendar name exists or timezone is unsupported

edit calendar --name <name-of-calendar> --property <property-name> <new-property-value>
- Edits calendar properties (name or timezone)
- Invalid if property is invalid or value is invalid

use calendar --name <name-of-calendar>
- Sets the active calendar context for event operations
- Required before executing event commands

copy event <eventName> on <dateStringTtimeString> --target <calendarName> to <dateStringTtimeString>
- Copies single event to target calendar at specified start time
- Times converted to target calendar's timezone

copy events on <dateString> --target <calendarName> to <dateString>
- Copies all events from a day to target calendar
- Times converted to target calendar's timezone

copy events between <dateString> and <dateString> --target <calendarName> to <dateString>
- Copies events in date range to target calendar
- Start date in target calendar sets the new interval start

**_CREATING EVENTS_**:\
create event <eventSubject> from <YYYY-MM-DDThh::mm> to <YYYY-MM-DDThh::mm>
- Creates an event in the calendar with subject string, from datetime to datetime
- Entering just YYYY-MM-DD means the event is all day (applies to ALL commands)

create event <eventSubject> from <YYYY-MM-DDThh::mm> to <YYYY-MM-DDThh::mm>
repeats <MTWRFSU> for <N> times
- Creates an event series that repeats N times on specific days. <MTWRFSU>
  is Monday, Tuesday, Wednesday, Thursday, Friday, Saturday, Sunday respectively.

create event <eventSubject> from <YYYY-MM-DDThh::mm> to <YYYY-MM-DDThh::mm>
repeats <MTWRFSU> until <dateString>
- Creates a series of all day events that repeat N times on specific week days.

create event <eventSubject> on <YYYY-MM-DD>
- Creates a single all day event.

create event <eventSubject> on <YYYY-MM-DD> repeats <MTWRFSU> for <N> times
- Creates a series of all day days that repeats N times on specific weekdays.

create event <eventSubject> on <YYYY-MM-DD> repeats <MTWRFSU> until <YYYY-MM-DD>
- Creates a series of all day events until a specific date (inclusive)

**_EDITING EVENTS_**:\
edit event <property> <eventSubject> from <YYYY-MM-DDThh::mm> to <YYYY-MM-DDThh::mm>
with <NewPropertyValue>
- Changes the property of a given event (does not matter if it is single or part of a series)

edit events <property> <eventSubject> from <YYYY-MM-DDThh::mm> with <NewPropertyValue>
- If the event is part of a series then the properties of all events in that series
  that start at or after the given date and time should be changed. SAME EFFECT as command
  above if not in series

edit series <property> <eventSubject> from <YYYY-MM-DDThh::mm> with <NewPropertyValue>
- If this event is part of a series then the properties of ALL events in that series
  should be changed. If this event is not part of a series then this command will have
  the same effect as the first edit command.

ALL THESE EDIT COMMANDS MUST USE <property> of SUBJECT, START, END, DESCRIPTION, LOCATION,
STATUS. These values are String, dateStringTTimeString, dateStringTTimeString, String,
String, String respectively.

**_QUERIES_**:\
print events on <YYYY-MM-DD>
- prints a bulleted list of all events on that day with their start and end times,
  (location if any)

print events from <YYYY-MM-DDThh::mm> to <YYYY-MM-DDThh::mm>
- prints a bulleted list of all events in the given time interval including their start
  and end times, (location if any)

show status on <YYYY-MM-DDThh::mm>
- shows the status of the user: if they have events scheduled on a given day and time,
  the user is busy. Otherwise, prints that they are available.

**_DISTRIBUTION OF WORK_**: \
**alan & roxy** 
- both worked on the new GUI implementation together and debugged aspects that were not working at first. 

