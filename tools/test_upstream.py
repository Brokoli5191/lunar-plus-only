import unittest

from upstream import palette, rewrite


class FilterTest(unittest.TestCase):
    def test_only_data_is_transferred(self):
        remote = 'private static final int[] PLUS_RGB = {0x112233, 0xabcdef}; void other() {}'
        local = 'private static final int[] COLORS = {0x111111};'
        self.assertEqual('private static final int[] COLORS = {\n        0x112233, 0xABCDEF\n    };',
                         rewrite(local, palette(remote)))

    def test_rejects_expressions_and_malformed_input(self):
        for bad in ['0x123456, code()', '', '0x12345', '0x000000', '0xAAAAAA,0xaaaaaa', '0x987654/*x*/']:
            with self.assertRaises(ValueError):
                palette('private static final int[] PLUS_RGB = {' + bad + '};')


if __name__ == '__main__':
    unittest.main()
