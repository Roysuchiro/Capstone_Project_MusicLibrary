<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <title>Music Library - Home</title>
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <style>
        * { box-sizing: border-box; margin: 0; padding: 0; }

        body {
            font-family: Arial, sans-serif;
            min-height: 100vh;
            display: flex;
            align-items: center;
            justify-content: center;
            color: #e5e7eb;
            background: #000;
            background-image:
                linear-gradient(135deg, rgba(88,28,135,0.65), rgba(17,24,39,0.9)),
                url("/images/homeback.jpg");
            background-size: cover;
            background-position: center;
            background-repeat: no-repeat;
        }

        .card {
            width: 90%;
            max-width: 420px;
            padding: 26px 22px;
            border-radius: 16px;
            background: rgba(15, 23, 42, 0.3); /* glass style */
            box-shadow:
                0 20px 40px rgba(0,0,0,0.8),
                0 0 0 1px rgba(148,163,184,0.2);
            backdrop-filter: blur(14px);
            -webkit-backdrop-filter: blur(14px);
            text-align: center;
        }

        .logo {
            font-size: 34px;
            margin-bottom: 8px;
        }

        .title {
            font-size: 24px;
            font-weight: 700;
            color: #f9fafb;
            margin-bottom: 6px;
        }

        .subtitle {
            font-size: 14px;
            color: #9ca3af;
            margin-bottom: 20px;
        }

        .divider {
            height: 1px;
            background: linear-gradient(to right, transparent, #4b5563, transparent);
            margin: 10px 0 18px;
        }

        .actions {
            display: flex;
            flex-direction: column;
            gap: 10px;
        }

        a.btn {
            display: block;
            width: 100%;
            padding: 11px 14px;
            border-radius: 999px;
            text-decoration: none;
            font-size: 14px;
            font-weight: 600;
            letter-spacing: 0.03em;
            text-transform: uppercase;
            transition: transform 0.12s ease, box-shadow 0.12s ease, background 0.12s ease;
        }

        a.primary {
            background: linear-gradient(135deg, #3b82f6, #06b6d4);
            color: #0b1120;
            box-shadow: 0 10px 25px rgba(37,99,235,0.5);
        }

        a.secondary {
            background: linear-gradient(135deg, #22c55e, #a3e635);
            color: #022c22;
            box-shadow: 0 10px 25px rgba(34,197,94,0.45);
        }

        a.outline {
            background: transparent;
            color: #e5e7eb;
            border: 1px solid rgba(148,163,184,0.6);
        }

        a.btn:hover {
            transform: translateY(-1px);
            box-shadow: 0 14px 30px rgba(0,0,0,0.8);
        }

        .footer-text {
            margin-top: 18px;
            font-size: 11px;
            color: #6b7280;
        }

        @media (min-width: 600px) {
            .card {
                padding: 30px 26px;
            }
            .title {
                font-size: 26px;
            }
            .subtitle {
                font-size: 15px;
            }
        }
    </style>
</head>
<body>

<div class="card">
    <div class="logo">🎧</div>
    <div class="title">${appName}</div>
    <div class="subtitle">Stream, manage, and explore your music in one sleek dashboard.</div>

    <div class="divider"></div>

    <div class="actions">
        <a href="/htmlFiles/login-user.html" class="btn primary">User Login</a>
        <a href="/htmlFiles/login-admin.html" class="btn secondary">Admin Login</a>
        <a href="/htmlFiles/register-user.html" class="btn outline">Register User</a>
    </div>
</div>

</body>
</html>