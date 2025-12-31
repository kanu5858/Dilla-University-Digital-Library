using System; 
using System.Diagnostics; 
using System.Reflection; 
using System.IO; 
 
class Program 
{ 
    [STAThread] 
    static void Main() 
    { 
        try 
        { 
            string jarPath = Path.Combine(Path.GetDirectoryName(Assembly.GetExecutingAssembly().Location), "DUDigital-Library-0.1.0-SNAPSHOT-executable.jar"); 
            if (!File.Exists(jarPath)) 
            { 
                MessageBox.Show("JAR file not found: " + jarPath, "Error", MessageBoxButtons.OK, MessageBoxIcon.Error); 
                return; 
            } 
 
            ProcessStartInfo psi = new ProcessStartInfo 
            { 
                FileName = "java.exe", 
                Arguments = "-jar \"" + jarPath + "\"", 
                UseShellExecute = false, 
                CreateNoWindow = true 
            }; 
            Process.Start(psi); 
        } 
        catch (Exception ex) 
        { 
            MessageBox.Show("Failed to start application: " + ex.Message, "Error", MessageBoxButtons.OK, MessageBoxIcon.Error); 
        } 
    } 
} 
