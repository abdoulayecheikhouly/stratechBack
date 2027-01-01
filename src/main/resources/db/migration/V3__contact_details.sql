-- Coordonnées de l'entreprise. Une valeur déjà saisie dans l'administration n'est pas remplacée.
update site_settings set phone = '+221 76 284 72 45' where id = 1 and phone = '';
update site_settings set email = 'contact@stratech.com' where id = 1 and email = '';
