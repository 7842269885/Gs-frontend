using System;
using MySqlConnector;

class Program
{
    static void Main()
    {
        string connString = "Server=localhost;Database=growsmart_db;User=root;Password=maggie05;";
        try
        {
            using (var conn = new MySqlConnection(connString))
            {
                conn.Open();
                Console.WriteLine("[FIX] Connected to database.");
                
                // 1. Fixing ProfileImage
                AddColumnIfMissing(conn, "Profiles", "ProfileImage", "LONGTEXT NOT NULL");

                // 2. Ensuring basic profile fields that were in the migration
                AddColumnIfMissing(conn, "Profiles", "FirstName", "LONGTEXT NOT NULL");
                AddColumnIfMissing(conn, "Profiles", "LastName", "LONGTEXT NOT NULL");
                AddColumnIfMissing(conn, "Profiles", "Phone", "LONGTEXT NOT NULL");
                AddColumnIfMissing(conn, "Profiles", "Address", "LONGTEXT NOT NULL");
                AddColumnIfMissing(conn, "Profiles", "CropInterests", "LONGTEXT NOT NULL");
                AddColumnIfMissing(conn, "Profiles", "NotifCultivation", "TINYINT(1) NOT NULL DEFAULT 1");
                AddColumnIfMissing(conn, "Profiles", "NotifWeather", "TINYINT(1) NOT NULL DEFAULT 1");
                AddColumnIfMissing(conn, "Profiles", "NotifMarket", "TINYINT(1) NOT NULL DEFAULT 0");

                Console.WriteLine("[FIX-COMPLETE] Database schema sync finished.");
            }
        }
        catch (Exception ex)
        {
            Console.WriteLine("[CRITICAL ERROR] " + ex.Message);
        }
    }

    static void AddColumnIfMissing(MySqlConnection conn, string table, string column, string typeSpec)
    {
        try {
            string checkSql = $"SHOW COLUMNS FROM {table} LIKE '{column}'";
            bool exists = false;
            using (var cmd = new MySqlCommand(checkSql, conn))
            {
                using (var reader = cmd.ExecuteReader())
                {
                    if (reader.Read()) exists = true;
                }
            }

            if (!exists)
            {
                Console.WriteLine($"[ALTER] Adding '{column}' to '{table}'...");
                string alterSql = $"ALTER TABLE {table} ADD {column} {typeSpec}";
                using (var cmd = new MySqlCommand(alterSql, conn))
                {
                    cmd.ExecuteNonQuery();
                    Console.WriteLine($"[SUCCESS] Column '{column}' added.");
                }
            }
        } catch (Exception ex) {
             Console.WriteLine($"[ERROR] FAILED adding {column}: {ex.Message}");
        }
    }
}
