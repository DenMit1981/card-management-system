1.Name of project: card-management-system

2.Project launch:
2.1 Using Docker
2.1.1 Build and run docker-compose with logs:
docker compose up --build
Build and run docker-compose without logs in detached mode:
docker compose up -d --build
Run docker-compose with logs:
docker-compose up
2.1.2 Stop and remove services:
docker-compose down

2.2 Build maven project:
mvn clean install

3.Port of the project:
http://localhost:8081

4.Names/emails/passwords/phones of users in database:
1. Anna / 1234 / anna@mail.com / ROLE_ADMIN
2. Bob / 4321 / bob@mail.com / ROLE_USER
3. Clara / 5678 / clara@mail.com / ROLE_USER
4. Denis / P@ssword1 / den@mail.com / ROLE_USER
5. Wally / 1111 / wally@mail.com / ROLE_USER

5.Configuration: resources/application.yaml

6.Database PostgreSQL connection:
Name: cardsystemdb
User: test
Password: test
Port: 5432

7.Rest controllers:
AuthenticationController:
registration(POST): http://localhost:8081/api/v1/auth/signup + body;
authentication(POST): http://localhost:8081/api/v1/auth/signin + body

8.UserController:
getAll(GET): http://localhost:8081/api/v1/users + parameters (by default - all users)
getById(GET): http://localhost:8081/api/v1/users/{userId};
changeRole(PUT): http://localhost:8081/api/v1/users/{userId}/change-role
deleteById(DELETE): http://localhost:8081/api/v1/users/{userId}

CardController:
create(POST): http://localhost:8081/api/v1/cards/add + body;
block(PUT): http://localhost:8081/api/v1/cards/{cardId}/block;
activate(PUT): http://localhost:8081/api/v1/cards/{cardId}/activate;
activate(DELETE): http://localhost:8081/api/v1/cards/{cardId};
getById(GET): http://localhost:8081/api/v1/cards/{cardId};
getAllCards(GET): http://localhost:8081/api/v1/cards/all + parameters (by default - all cards)
getUserCards(GET): http://localhost:8081/api/v1/cards/my + parameters (by default - all current user's cards)
requestBlock(POST): http://localhost:8081/api/v1/cards/block-request + body;
transfer(POST): http://localhost:8081/api/v1/cards/transfer + body;
getBalance(GET): http://localhost:8081/api/v1/cards/{cardId}/balance;
getTransferByIdForCurrentUser(GET): http://localhost:8081/api/v1/cards//transfer/{transferId};

9.Tests:
CardControllerTest
CardServiceImplTest

10.Swagger UI: http://localhost:8081/card-management-system/swagger-ui.html