oms-api/frontapi/myorderdetail/order/info/get?orderCode=241111376566296004

可选商品 列表  supportedReturnTypes.type= 2
商品名称 = orders.items.productCname
商品图片 = orders.items.productPicPath
商品数量 = orders.items.productItemNum
商品金额（单价） = orders.items.productPriceSale
已售后x件 = orders.items.supportedReturnTypes.returnedReturnProductItemNum
可售后x件 = orders.items.supportedReturnTypes.availableReturnProductItemNum

以下商品已售后 （supportedReturnTypes为空，或者 orders.items.supportedReturnTypes.availableReturnProductItemNum = 0）
商品名称 = orders.items.productCname
商品图片 = orders.items.productPicPath
商品数量 = orders.items.productItemNum
商品金额（单价） = orders.items.productPriceSale

{
"4000":[
{
"name":"待审核",
"note":"正在加快审核中，请耐心等待",
"conds":[

            ]
        }
    ],
    "4010":[
        {
            "name":"退款中",
            "note":"商家已同意，退款处理中",
            "conds":[
                "type == 1 || type == 2"
            ]
        },
        {
            "name":"商家已同意退货",
            "note":"",
            "conds":[
                "type == 3 && goodsReturnType == 0"
            ]
        },
        {
            "name":"商家已同意退货",
            "note":"请尽快选择上门时间",
            "conds":[
                "type == 3 && goodsReturnType == 1 && arriveStoreStartTime == null"
            ]
        },
        {
            "name":"商家已同意退货",
            "note":"请保持手机畅通，等待骑手上门取货",
            "conds":[
                "type == 3 && goodsReturnType == 1 && arriveStoreStartTime != null"
            ]
        }
    ],
    "4020":[
        {
            "name":"未通过审核",
            "note":"",
            "conds":[

            ]
        }
    ],
    "4030":[
                {
            "name":"退货处理中",
            "note":"正在加速处理中，请耐心等待",
            "conds":[
                "type == 3 && goodsReturnType == 1 && arriveStoreStartTime != null"
            ]
        },
        {
            "name":"退款中",
            "note":"商家已同意，退款处理中",
            "conds":[

            ]
        }
    ],
    "4040":[
        {
            "name":"退款中",
            "note":"商家已同意，退款处理中",
            "conds":[

            ]
        }
    ],
    "4041":[
        {
            "name":"未通过审核",
            "note":"",
            "conds":[

            ]
        }
    ],
    "4099":[
        {
            "name":"退款成功",
            "note":"退款成功，请注意查收账户",
            "conds":[

            ]
        }
    ],
    "9000":[
        {
            "name":"已取消售后",
            "note":"",
            "conds":[

            ]
        }
    ]
}