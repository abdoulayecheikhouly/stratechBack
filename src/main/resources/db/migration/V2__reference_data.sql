insert into category (name, slug, description, position) values
    ('Ordinateurs et accessoires', 'ordinateurs-et-accessoires', 'Postes fixes, portables, écrans et périphériques.', 1),
    ('Logiciels', 'logiciels', 'Logiciels de gestion, bureautique et sécurité.', 2),
    ('Bureautique et multimédia', 'bureautique-et-multimedia', 'Impression, numérisation et équipements multimédia.', 3),
    ('Réseaux et serveurs', 'reseaux-et-serveurs', 'Commutateurs, points d''accès et serveurs pour relier vos équipes.', 4),
    ('Télésurveillance', 'telesurveillance', 'Caméras et enregistreurs pour surveiller vos sites.', 5),
    ('Contrôle d''accès', 'controle-d-acces', 'Lecteurs et systèmes de gestion des entrées.', 6),
    ('Matériel de conférence', 'materiel-de-conference', 'Projection, son et équipement des salles de réunion.', 7);

insert into site_page (title, slug, placement, status, built_in, position) values
    ('Accueil', 'accueil', 'MENU', 'PUBLISHED', true, 1),
    ('Solutions', 'solutions', 'MENU', 'PUBLISHED', true, 2),
    ('Produits', 'produits', 'MENU', 'PUBLISHED', true, 3),
    ('Entreprise', 'entreprise', 'MENU', 'PUBLISHED', true, 4),
    ('Mentions légales', 'mentions-legales', 'FOOTER', 'DRAFT', false, 5),
    ('Politique de confidentialité', 'confidentialite', 'FOOTER', 'DRAFT', false, 6);

insert into site_settings (id, site_name, tagline, accent_color, secondary_color, seo_title, seo_description) values
    (1, 'STRATECH', 'Rooted in connectivity', '#DB9A55', '#2C4C5D',
     'STRATECH : réseaux, logiciels et équipements',
     'STRATECH conçoit, installe et maintient les systèmes qui relient votre entreprise.');
