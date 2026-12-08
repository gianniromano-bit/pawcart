INSERT INTO centre (name, city, province) VALUES
 ('GTA Hub','Mississauga','ON'),
 ('East Hub','Ottawa','ON'),
 ('West Hub','Calgary','AB');

-- item_id values match the item ids seeded in the primary PawCart app
INSERT INTO stock_level (item_id, sku, item_name, centre_id, quantity, reorder_level, last_updated) VALUES
 (1,'RC-DOG-10','Dry Dog Food 10kg',1,42,10,CURRENT_TIMESTAMP),
 (1,'RC-DOG-10','Dry Dog Food 10kg',2,18,10,CURRENT_TIMESTAMP),
 (2,'KG-DOG-01','Classic Chew Toy',1,8,10,CURRENT_TIMESTAMP),
 (3,'HZ-CAT-05','Cat Flea Treatment',1,0,5,CURRENT_TIMESTAMP),
 (3,'HZ-CAT-05','Cat Flea Treatment',2,30,5,CURRENT_TIMESTAMP),
 (4,'OR-CAT-05','Grain-Free Cat Food 5kg',1,25,10,CURRENT_TIMESTAMP),
 (5,'KT-BRD-02','Parrot Seed Mix 2kg',3,5,8,CURRENT_TIMESTAMP),
 (6,'KT-SML-01','Hamster Exercise Wheel',1,60,15,CURRENT_TIMESTAMP),
 (7,'HZ-DOG-07','Slicker Grooming Brush',2,33,10,CURRENT_TIMESTAMP),
 (8,'KG-DOG-09','Adjustable Nylon Collar',3,70,20,CURRENT_TIMESTAMP);
