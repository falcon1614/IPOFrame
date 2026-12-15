
-- ==================================================
-- IPOFrame Global IPO Intelligence Platform
-- V5: Initial Global Reference Data
-- ==================================================


-- 1. COUNTRIES AND MARKET JURISDICTIONS

INSERT INTO reference.countries (
    country_code,
    country_code_alpha3,
    name,
    region
)
VALUES
    ('IN', 'IND', 'India', 'Asia'),
    ('US', 'USA', 'United States', 'North America'),
    ('GB', 'GBR', 'United Kingdom', 'Europe'),
    ('HK', 'HKG', 'Hong Kong', 'Asia'),
    ('SG', 'SGP', 'Singapore', 'Asia'),
    ('JP', 'JPN', 'Japan', 'Asia'),
    ('CN', 'CHN', 'China', 'Asia'),
    ('CA', 'CAN', 'Canada', 'North America'),
    ('AU', 'AUS', 'Australia', 'Oceania'),
    ('DE', 'DEU', 'Germany', 'Europe'),
    ('FR', 'FRA', 'France', 'Europe'),
    ('KR', 'KOR', 'South Korea', 'Asia'),
    ('TW', 'TWN', 'Taiwan', 'Asia'),
    ('AE', 'ARE', 'United Arab Emirates', 'Asia'),
    ('SA', 'SAU', 'Saudi Arabia', 'Asia'),
    ('BR', 'BRA', 'Brazil', 'South America'),
    ('ID', 'IDN', 'Indonesia', 'Asia'),
    ('MY', 'MYS', 'Malaysia', 'Asia'),
    ('TH', 'THA', 'Thailand', 'Asia'),
    ('ZA', 'ZAF', 'South Africa', 'Africa'),
    ('NZ', 'NZL', 'New Zealand', 'Oceania'),
    ('PH', 'PHL', 'Philippines', 'Asia'),
    ('VN', 'VNM', 'Vietnam', 'Asia');


-- 2. CURRENCIES

INSERT INTO reference.currencies (
    currency_code,
    name,
    symbol,
    minor_units
)
VALUES
    ('INR', 'Indian Rupee', '₹', 2),
    ('USD', 'US Dollar', '$', 2),
    ('GBP', 'Pound Sterling', '£', 2),
    ('HKD', 'Hong Kong Dollar', 'HK$', 2),
    ('SGD', 'Singapore Dollar', 'S$', 2),
    ('JPY', 'Japanese Yen', '¥', 0),
    ('CNY', 'Chinese Yuan', '¥', 2),
    ('CAD', 'Canadian Dollar', 'C$', 2),
    ('AUD', 'Australian Dollar', 'A$', 2),
    ('EUR', 'Euro', '€', 2),
    ('KRW', 'South Korean Won', '₩', 0),
    ('TWD', 'New Taiwan Dollar', 'NT$', 2),
    ('AED', 'UAE Dirham', 'د.إ', 2),
    ('SAR', 'Saudi Riyal', 'ر.س', 2),
    ('BRL', 'Brazilian Real', 'R$', 2),
    ('IDR', 'Indonesian Rupiah', 'Rp', 2),
    ('MYR', 'Malaysian Ringgit', 'RM', 2),
    ('THB', 'Thai Baht', '฿', 2),
    ('ZAR', 'South African Rand', 'R', 2),
    ('NZD', 'New Zealand Dollar', 'NZ$', 2),
    ('PHP', 'Philippine Peso', '₱', 2),
    ('VND', 'Vietnamese Dong', '₫', 0);


-- 3. STOCK EXCHANGES

INSERT INTO reference.exchanges (
    mic,
    name,
    short_name,
    country_code,
    default_currency_code,
    timezone,
    website
)
VALUES
    (
        'XNSE', 'National Stock Exchange of India',
        'NSE', 'IN', 'INR', 'Asia/Kolkata',
        'https://www.nseindia.com'
    ),
    (
        'XBOM', 'BSE Limited',
        'BSE', 'IN', 'INR', 'Asia/Kolkata',
        'https://www.bseindia.com'
    ),
    (
        'XNYS', 'New York Stock Exchange',
        'NYSE', 'US', 'USD', 'America/New_York',
        'https://www.nyse.com'
    ),
    (
        'XNAS', 'Nasdaq',
        'NASDAQ', 'US', 'USD', 'America/New_York',
        'https://www.nasdaq.com'
    ),
    (
        'XLON', 'London Stock Exchange',
        'LSE', 'GB', 'GBP', 'Europe/London',
        'https://www.londonstockexchange.com'
    ),
    (
        'XHKG', 'Hong Kong Stock Exchange',
        'HKEX', 'HK', 'HKD', 'Asia/Hong_Kong',
        'https://www.hkex.com.hk'
    ),
    (
        'XSES', 'Singapore Exchange',
        'SGX', 'SG', 'SGD', 'Asia/Singapore',
        'https://www.sgx.com'
    ),
    (
        'XTKS', 'Tokyo Stock Exchange',
        'TSE', 'JP', 'JPY', 'Asia/Tokyo',
        'https://www.jpx.co.jp'
    ),
    (
        'XSHG', 'Shanghai Stock Exchange',
        'SSE', 'CN', 'CNY', 'Asia/Shanghai',
        'https://www.sse.com.cn'
    ),
    (
        'XSHE', 'Shenzhen Stock Exchange',
        'SZSE', 'CN', 'CNY', 'Asia/Shanghai',
        'https://www.szse.cn'
    ),
    (
        'XTSE', 'Toronto Stock Exchange',
        'TSX', 'CA', 'CAD', 'America/Toronto',
        'https://www.tsx.com'
    ),
    (
        'XASX', 'Australian Securities Exchange',
        'ASX', 'AU', 'AUD', 'Australia/Sydney',
        'https://www.asx.com.au'
    ),
    (
        'XETR', 'Xetra',
        'XETRA', 'DE', 'EUR', 'Europe/Berlin',
        'https://www.xetra.com'
    ),
    (
        'XPAR', 'Euronext Paris',
        'EURONEXT PARIS', 'FR', 'EUR', 'Europe/Paris',
        'https://www.euronext.com'
    ),
    (
        'XKRX', 'Korea Exchange',
        'KRX', 'KR', 'KRW', 'Asia/Seoul',
        'https://www.krx.co.kr'
    ),
    (
        'XTAI', 'Taiwan Stock Exchange',
        'TWSE', 'TW', 'TWD', 'Asia/Taipei',
        'https://www.twse.com.tw'
    ),
    (
        'XDFM', 'Dubai Financial Market',
        'DFM', 'AE', 'AED', 'Asia/Dubai',
        'https://www.dfm.ae'
    ),
    (
        'XADS', 'Abu Dhabi Securities Exchange',
        'ADX', 'AE', 'AED', 'Asia/Dubai',
        'https://www.adx.ae'
    ),
    (
        'XSAU', 'Saudi Exchange',
        'TADAWUL', 'SA', 'SAR', 'Asia/Riyadh',
        'https://www.saudiexchange.sa'
    ),
    (
        'BVMF', 'B3',
        'B3', 'BR', 'BRL', 'America/Sao_Paulo',
        'https://www.b3.com.br'
    ),
    (
        'XIDX', 'Indonesia Stock Exchange',
        'IDX', 'ID', 'IDR', 'Asia/Jakarta',
        'https://www.idx.co.id'
    ),
    (
        'XKLS', 'Bursa Malaysia',
        'BURSA', 'MY', 'MYR', 'Asia/Kuala_Lumpur',
        'https://www.bursamalaysia.com'
    ),
    (
        'XBKK', 'Stock Exchange of Thailand',
        'SET', 'TH', 'THB', 'Asia/Bangkok',
        'https://www.set.or.th'
    ),
    (
        'XJSE', 'Johannesburg Stock Exchange',
        'JSE', 'ZA', 'ZAR', 'Africa/Johannesburg',
        'https://www.jse.co.za'
    ),
    (
        'XNZE', 'New Zealand Exchange',
        'NZX', 'NZ', 'NZD', 'Pacific/Auckland',
        'https://www.nzx.com'
    ),
    (
        'XPHS', 'Philippine Stock Exchange',
        'PSE', 'PH', 'PHP', 'Asia/Manila',
        'https://www.pse.com.ph'
    ),
    (
        'XSTC', 'Ho Chi Minh Stock Exchange',
        'HOSE', 'VN', 'VND', 'Asia/Ho_Chi_Minh',
        'https://www.hsx.vn'
    );


-- 4. OFFICIAL DATA SOURCE REGISTRY

INSERT INTO reference.data_sources (
    source_code,
    source_name,
    source_type,
    country_code,
    website_url,
    is_official,
    metadata
)
VALUES
    (
        'IN_SEBI',
        'Securities and Exchange Board of India',
        'REGULATOR', 'IN',
        'https://www.sebi.gov.in',
        TRUE,
        '{"integration_status":"PLANNED"}'
    ),
    (
        'US_SEC_EDGAR',
        'SEC EDGAR',
        'REGULATOR', 'US',
        'https://www.sec.gov/edgar',
        TRUE,
        '{"integration_status":"PLANNED"}'
    ),
    (
        'GB_FCA',
        'Financial Conduct Authority',
        'REGULATOR', 'GB',
        'https://www.fca.org.uk',
        TRUE,
        '{"integration_status":"PLANNED"}'
    ),
    (
        'HK_SFC',
        'Securities and Futures Commission',
        'REGULATOR', 'HK',
        'https://www.sfc.hk',
        TRUE,
        '{"integration_status":"PLANNED"}'
    ),
    (
        'SG_MAS',
        'Monetary Authority of Singapore',
        'REGULATOR', 'SG',
        'https://www.mas.gov.sg',
        TRUE,
        '{"integration_status":"PLANNED"}'
    );


-- 5. REGISTER EXCHANGES AS DATA SOURCES

INSERT INTO reference.data_sources (
    source_code,
    source_name,
    source_type,
    country_code,
    website_url,
    is_official,
    metadata
)
SELECT
    'EXCHANGE_' || mic,
    name,
    'EXCHANGE',
    country_code,
    website,
    TRUE,
    jsonb_build_object(
        'exchange_mic', mic,
        'integration_status', 'PLANNED'
    )
FROM reference.exchanges;


-- 6. VALIDATE EXCHANGE TIMEZONES

DO $$
BEGIN
    IF EXISTS (
        SELECT 1
        FROM reference.exchanges e
        WHERE NOT EXISTS (
            SELECT 1
            FROM pg_timezone_names tz
            WHERE tz.name = e.timezone
        )
    ) THEN
        RAISE EXCEPTION
            'Invalid exchange timezone detected';
    END IF;
END;
$$;

