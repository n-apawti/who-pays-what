# Splity user guide

This is a guide on how to use our app.  

After starting the application, the user is shown to the start page, which is where he can choose to do different things:
1. Going to settings page, so he can set his preferences for app language, currency, and style(for high contrast). He can also choose the server he wants to connect to. After saving his settings, they will persist throughout all the sessions, until changed.
2. For ADMIN, he can choose to go to a special code protected environment where he can see all the events, delete them, import saved ones or export them(make a backup in personal storage). To enter this environment he needs to enter a password that is generated in the server console upon starting the server.
3. The user can choose to create a new event, by writing the desired name and clicking the create button. After clicking the button he will be redirected to the contact details page where personal info needs to be inserted(name, email, iban and bic). After clicking ok, the event is created and the user is redirected to the event page. He can also choose to abort the event creation by clicking the abort button.
4. The user can join an already existing event by in inserting the event code and pressing the join button. From here the flow is the same as the one for creating a new event.
5. Lastly, if the user has already been part of events, he can see the 6 most recent accessed ones in the bottom list. By clicking on one, he is redirected to the page of that event.
6. There is also possibility to check credentials(email from which emails are sent -> team email)

The most complex page of the application is the event page. On this page, the user can do the following actions:
1. By pressing the back to Start button in top left, you go to the start page
2. By pressing the invite button on the left last button, the user can see the code of the event, so he can share it to his event mates, or can send invites by email
3. By pressing the edit button in the middle top, the name of the event can be changed. Press save to save the changes
4. To manually add a new participant to the event, press the add button on the left
5. To edit or delete an existing participant, click on his name in the participant dropdown list. After the click, the user is redirected to the contact details, with the current info of the participant in the fields. After changing the information, press ok. Press abort if you want to abort the operation, or delete if you wish to delete the participant form the event.
6. In the middle of the event screen, the user can see a dropdown list for expenses containing all participant. By clicking on a name, the table in the middle will let you filter the expenses on: including the selected participant or expenses from that participant.
7. As said before, the middle of the screen contains a table with the expenses of the event. On the main screen of the table, the user sees all the expenses of te event in the chosen currency. By clicking on a participant as explained in 6. the user can see expenses filter based on his name: click the Including.. button to see expenses that include that participant(from or to him); click the From.. button to see only expenses paid by him. Any expense shows the payer, amount and type of expense(travel, food etc.). If you want more info about the expense, press the expand button(arrow). This will show additional info as: beneficiaries and description of expense(if any).  
If you want to edit/delete an expense, click edit on the expense in the table. This will redirect the user to the expense page, with the current info of the event inserted in the fields. Press the delete button to delete the expense, press the ok button after editing it to save the changes. Click abort if you wish to give up your changes. The expense page is explained in more detail in point 10.
If you want more info about the expense, press the expand button(arrow). This will show additional info as: beneficiaries and description of expense(if any).
8. On the right of the table, the user can see the total amount spent in the respective event.
9. By pressing the Statistics button in bottom left, user is redirected to a page that shows a pie chart, representing the split between types of expenses. Press the back button to go back to event page
10. Click the add expense button to add a new expense. After click, user is redirected to expense page. Here info as name, amount, currency, date and type are required. A description can also be written. By holding CTRL and clicking on participants, user can select multiple beneficiaries for the expense. Press ok to save the expense in the event. Press abort if you want to give up your changes and go back to the event page.
11. Press the Debt button on the bottom to see al debts. By clicking invite to pay, the user can send an email to the participant that owes money. By clicking settle, the user can mark the debt as payed. Press arrow to extend info about debt. Press the back button to go back to the event page.

Admin page sorting options:
to sort by last-activity click on the last activity column header
to sort by event-name click on the name column header
to sort by creation date click on the creation date column header

How to use the application solely from the keyboard:
Press TAB to navigate through buttons/text fields. Press ENTER to press a button.  

For Start Screen:
CTRL + R to go to text field for creating an event
CTRL + J to go to text field for joining an event
Press ENTER to press the button

For Event Screen:
CTRL + P to add a new participant
CTRL + E to add a new expense

ESC to go back to the previous page


WEBSOCKETS implemented on the table of expenses, so the user can see in real time the changes made by other users. Also implemented on the table with events for ADMIN, so he can see in real time the changes made by other users.

LONG POLLING implemented for the debt page, so the user can see in real time the changes made by other users.

User can choose the custom language from settings, but needs to fill all necessary fields in the language bundle language_fr.properties

