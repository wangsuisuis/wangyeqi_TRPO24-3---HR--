-- ---------------------------------------------------------------------------
-- V3: учётные записи для демонстрации.
-- Пароль обеих учётных записей — 123, хранится в виде BCrypt-хеша
-- (соль и параметр стоимости заложены в саму строку).
-- ---------------------------------------------------------------------------

insert into app_users (username, password, full_name, role, enabled)
select 'hr',
       '$2a$10$pj5OCSUrob.cpxCFguADIOs..UJIGZv4LWSkpaMGignQYh0ke3WD2',
       'Ван Еци (менеджер по кадрам)',
       'HR',
       true
where not exists (select 1 from app_users where username = 'hr');

insert into app_users (username, password, full_name, role, enabled)
select 'admin',
       '$2a$10$pj5OCSUrob.cpxCFguADIOs..UJIGZv4LWSkpaMGignQYh0ke3WD2',
       'Ван Еци (администратор)',
       'ADMIN',
       true
where not exists (select 1 from app_users where username = 'admin');
