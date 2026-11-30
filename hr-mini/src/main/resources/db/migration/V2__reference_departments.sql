-- ---------------------------------------------------------------------------
-- V2: справочник подразделений.
-- Вставки идемпотентны: повторный запуск не создаёт дублей, что позволяет
-- применять миграции и к уже существующей базе.
-- ---------------------------------------------------------------------------

insert into departments (name)
select 'Отдел разработки'
where not exists (select 1 from departments where name = 'Отдел разработки');

insert into departments (name)
select 'Отдел кадров'
where not exists (select 1 from departments where name = 'Отдел кадров');

insert into departments (name)
select 'Бухгалтерия'
where not exists (select 1 from departments where name = 'Бухгалтерия');

insert into departments (name)
select 'Отдел продаж'
where not exists (select 1 from departments where name = 'Отдел продаж');
