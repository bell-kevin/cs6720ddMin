<a name="readme-top"></a>

# 

Implementation: Simplifying a unit test using ddmin algorithm
Due: Thu Oct 30, 2025 11:59pmDue: Thu Oct 30, 2025 11:59pm
Ungraded, 200 Possible Points200 Points Possible
Attempt
In Progress
NEXT UP: Submit Assignment
Unlimited Attempts Allowed

If you are working in C#, you can use any open-source C# project or a project that you created. Your solution should be able to reduce the programs. 

If you are working in C or C++, please have a look at tools like C-Reduce and CHISEL. 

You can use a programming language other than Java, but your work must demonstrate that you can reduce two distinct unit tests while keeping the functionality. 

https://github.com/amchristi/hddRASS/blob/master/HDD/src/JReduce/BuildAndRunAnts.java

Links to an external site.

https://github.com/amchristi/hddRASS/blob/master/HDD/src/JReduce/BuildAndRunAnts.java


package JReduce;

import Helper.Command;
import Helper.Debugger;
import Helper.FileReaderUtil;
import Helper.Globals;

import java.io.IOException;
import java.util.List;

/**
 * Created by root on 1/28/17.
 */

// This class can be used for both ants and maven
public class BuildAndRunAnts extends BuildAndRunAbstract {
    private long TIME_TO_WAIT_BEFORE_GIVING_UP;
    public String antCompileCommand;
    public String antRuncommand;
    //public String testSuiteName;

    public BuildAndRunAnts(String buildCommand, String testsuitename, String runCommand, String buildSuccessString, String runSuccessString){
        this.buildCommand = buildCommand;
        this.antCompileCommand = buildCommand;
        this.antRuncommand = runCommand;
        this.tester = tester;
        Globals.TEST_RUNNING_TIME_OUT = 90;
        this.TIME_TO_WAIT_BEFORE_GIVING_UP = Globals.TEST_RUNNING_TIME_OUT * 1000;
        this.testSuiteName = testsuitename;
        this.buildSuccessString = buildSuccessString;
        this.runSuccessString = runSuccessString;
        this.runCommand = runCommand;
        this.testSuiteName = testsuitename;


    }

    public boolean build(){
        boolean result = false;
        this.antCompileCommand =  this.buildCommand;

            if(!this.buildCommand.isEmpty()){

                Command.exec(new String[]{"bash","-c",this.antCompileCommand +   " &> "  + Globals.compileOutputPath});
                try {
                    //result =  (FileReaderUtil.Contains(Globals.compileOutputPath,"BUILD SUCCESS"));
                    result =  (FileReaderUtil.Contains(Globals.compileOutputPath,this.buildSuccessString));
                } catch (IOException e) {
                    e.printStackTrace();
                }

                return result;
            }
         return result;
    }
    public boolean run() throws IOException {

        try{
            ThreadedAntRunner threadedrunner = new ThreadedAntRunner(this);
            threadedrunner.start();
            // if infinite loop is introduced
            // give up and return test suite run result as false;
            Debugger.log(TIME_TO_WAIT_BEFORE_GIVING_UP);
            threadedrunner.join(TIME_TO_WAIT_BEFORE_GIVING_UP);

            threadedrunner.interrupt();
            threadedrunner.stop();
            if(!threadedrunner.GetResult())
                return false;
        }
        catch(InterruptedException ex){
            System.out.println("****************** thread interrupted ********************************");
        }


        return true;
    }


}

 

Some important notes:

You have two UrlValidator.java file. You need to  use one that is under routines folder. That is the one where you can create the bug. 

Useful commands:

 mvn -Dtest=UrlValidatorTest  test 

This command will run all tests in UrlValidatorTest

mvn -Dtest=UrlValidatorTest#testIsValidScheme  test 

This command will run a single test testIsValidScheme from the UrlValidatorTest class. 

mvn -Dtest=UrlValidatorTest#testIsValidScheme  test > /home/ubuntu/temp.txt 

This command will run the single test and store the information of the test run in a file called temp.txt. For windows, you need to figure out the command. 

In the temp.txt file, you can look for a string like:

Tests run: 1, Failures: 0, Errors: 0, Skipped: 0

Failures: 0 means your test passed. 

Failures: 1 means your test failed. 

 

Implement the ddmin algorithm to simplify JUnit tests. 

Assume the test to consist of expression or definition statements. Assume that the test does not have if, for, while, case, etc. This will significantly simplify the algorithm. If we allowed hierarchical structure like if, for, while, etc. we may need to implement HDD. 

The Junit test will be a method. This method will have a single block statement. Within the block statement, you will have N statements. You need to apply ddmin on this N statements. The ddmin implementation for JUnit tests will have the following properties. 

Objective : Keep the failure.

Delta: statement of Junit method as defined by JavaParser statement. 

You will only need to use the remove or delete operation to remove statements from the JUnit tests. 

I will provide an example test and a bug. Based on the test that I provided, you need to come up with one more Junit test and a bug.

You need to demonstrate your implementation by showing that your implementation can simply/minimize both the tests. 

 

Bug 1:

 

For More latest code, in the UrlValidator.java class under routines folder (pleaes don't use the other UrlValidator.java file that is still there)

You can change following:

    if ("file".equals(scheme) && (authority == null || "".equals(authority))) {// Special case - file: allows an empty authority
    return true; // this is a local file - nothing more to do here
    }
    if ("file".equals(scheme) && authority != null && authority.contains(":")) {
    return false;
    }

In the code above, you need to flip one of the boolean condtion. Change return true to return false or return false to return true. You need to make only one change. It should make the testValidator276 test fail. 

 

In the UrlValidator.java class, in isValid method, 

if (!"".equals(authority)) {
                if (authority.contains(":")) {
                   // but cannot allow trailing :
                    //arpit changed from false to true. 
                    return true;
                }
            } 

Because of that, one test started failing. testValidator276. 

mvn -Dtest=UrlValidatorTest#testValidator276  test 

The test fails. 

Most components of the test testValidator276 are unnecessary for failure. You should be able to simplify most of the test. 

 

Bug 2:

Bug of your choice. 

A failed test of your choice. Please select a test that doesn't have if-else, loop, etc in it. Just like the test that I picked for the previous bug. 

To submit:

1. Your source code to demonstrate the implementation of the DDMIN algorithm. 

2. Simplified testValidator276 test. Or the test that you used for another programming language. 

3. Simplified test for the "your choice" bug. You can submit 2 and 3 in a single file. Or the test that you used for another programming language. 

 

Notes:

The only mutation operation that you need from the previous assignment is removing a statement. 

Just like you removed the additional statement ans = ans -1 from the subtract method in the previous assignment.  

Just run a single test, the test that you want to simplify. Running all tests may take very long and you may need to run DDMIN implementation very long before it can produce results. 

--------------------------------------------------------------------------------------------------------------------------
== We're Using GitHub Under Protest ==

This project is currently hosted on GitHub.  This is not ideal; GitHub is a
proprietary, trade-secret system that is not Free and Open Souce Software
(FOSS).  We are deeply concerned about using a proprietary system like GitHub
to develop our FOSS project. I have a [website](https://bellKevin.me) where the
project contributors are actively discussing how we can move away from GitHub
in the long term.  We urge you to read about the [Give up GitHub](https://GiveUpGitHub.org) campaign 
from [the Software Freedom Conservancy](https://sfconservancy.org) to understand some of the reasons why GitHub is not 
a good place to host FOSS projects.

If you are a contributor who personally has already quit using GitHub, please
email me at **bellKevin@pm.me** for how to send us contributions without
using GitHub directly.

Any use of this project's code by GitHub Copilot, past or present, is done
without our permission.  We do not consent to GitHub's use of this project's
code in Copilot.

![Logo of the GiveUpGitHub campaign](https://sfconservancy.org/img/GiveUpGitHub.png)

<p align="right"><a href="#readme-top">back to top</a></p>
