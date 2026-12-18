-- ---------------------------------------------------------------------------
-- V3: учётные записи для демонстрации.
-- Пароль обеих учётных записей — 123, хранится в виде BCrypt-хеша
-- (соль и параметр стоимости заложены в саму строку).
-- V3: 演示用账号。
-- 两个账号的密码都是 123，以 BCrypt 哈希保存
-- （盐和 cost 参数都包含在字符串里）。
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
