#include <stdarg.h>
#include <stddef.h>
#include <setjmp.h>
#include <cmocka.h>

//#include "math.h"

int plus1(int n);

static void test_plus1(void **state)
{
	(void) state;

	assert_int_equal(plus1(10), 11);
	assert_int_equal(plus1(-5), -4);
}

int main(void)
{
	const struct CMUnitTest tests[] = {
		cmocka_unit_test(test_plus1),
	};

	return cmocka_run_group_tests(tests, NULL, NULL);
}