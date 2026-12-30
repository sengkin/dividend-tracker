-- Made-up companies and numbers. No real market data.
insert into holding (stock_code, units, unit_cost, version) values
    ('DEMO-BANK', 1000, 8.0000, 0),
    ('DEMO-REIT', 2000, 1.5000, 0);

insert into dividend (holding_id, paid_on, per_unit)
select id, date '2026-03-31', 0.2500 from holding where stock_code = 'DEMO-BANK'
union all
select id, date '2026-09-30', 0.2300 from holding where stock_code = 'DEMO-BANK'
union all
select id, date '2026-06-30', 0.0450 from holding where stock_code = 'DEMO-REIT';
