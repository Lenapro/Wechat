                                                     NOTRE IDEE DE PROJET LIBRE

Pour notre projet libre on voudrait bien partir sur une plateforme de mise en relation entre utilisateurs avec des fonctionnalités de communication. Dans ce cas on aura pour options: 

- l'ajout d'un user présent sur notre plateforme 
- la possibilité de créer une conversation avec ce dernier tout en lui envoyant des messages
- afficher les profils de chaque utilisateur et de leur localisation à savoir où se trouve ce dernier
- la possibilité de modifier son addresse, son profil
- donner la possibilité à chaque user d'ajouter des photos de profil

- avoir trois rôles tel que celui de ``USER``, ``ADMINISTRATEUR``, ``MODERATEUR``

- ``le user`` aura juste le droit de voir les profils des autres utilisateurs, et de modifier ses données à lui 
- ``l'administrateur`` aura tous les droits sur les données de l'application c'est à dire (gestion d'addresse, gestion d'utilisateurs, etc, ...)
- ``le modérateur`` lui il sera là pour vérifier si les consignes sont bien respecter à savoir si les photos de profil sont conformes, en gros si les règles communautaires sont respectées.

                                                    NOTRE BASE DE DONNEES 

En ce qui concerne notre base de données nous avons actuellement deux entitées à savoir ``l'entité user``et ``l'entité addresses``. Pour notre projet libre on a déjà eu à rajouter deux entités à savoir l'entité ``conversation``et l'entité ``messages``. On aimerait par la suite rajouter une entité ``notifications``. Du coup notre base de données donnera: 


1- users:
    id (clé primaire)
    username
    email
    password
    role (par exemple, 'admin', 'user', etc.)
    address_id (clé étrangère vers la table addresses)
    created_at
    updated_at

2- addresses:
    id (clé primaire)
    street
    city
    state
    zip_code
    country

3- conversations:
    id (clé primaire)
    user1_id (clé étrangère vers la table users)
    user2_id (clé étrangère vers la table users)
    created_at
    updated_at

4- messages:
    id (clé primaire)
    content
    sender_id (clé étrangère vers la table users)
    conversation_id (clé étrangère vers la table conversations)
    created_at
    updated_at

5- notifications:
    id : identifiant unique de la notification (clé primaire)
    user_id : identifiant de l'utilisateur concerné par la notification (clé étrangère faisant référence à la table "user")
    message : contenu de la notification
    read : indique si la notification a été lue ou non


                                                    NOS TECHNOLOGIES

                                Pour la partie Front on restera sur du React Js 


        