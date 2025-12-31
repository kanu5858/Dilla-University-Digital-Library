Set objShell = CreateObject("WScript.Shell") 
Set objFSO = CreateObject("Scripting.FileSystemObject") 
strPath = objFSO.GetParentFolderName(WScript.ScriptFullName) 
objShell.Run strCommand, 1, False 
