package com.khatirdaricafe.pos.data.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.khatirdaricafe.pos.data.entity.InvoiceEntity;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Long;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class InvoiceDao_Impl implements InvoiceDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<InvoiceEntity> __insertionAdapterOfInvoiceEntity;

  private final EntityDeletionOrUpdateAdapter<InvoiceEntity> __updateAdapterOfInvoiceEntity;

  private final SharedSQLiteStatement __preparedStmtOfUpdateInvoiceMeta;

  public InvoiceDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfInvoiceEntity = new EntityInsertionAdapter<InvoiceEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `invoices` (`id`,`invoiceNumber`,`dateTime`,`customerName`,`customerPhone`,`itemsJson`,`subtotal`,`discountType`,`discountValue`,`finalAmount`,`savedFilePath`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final InvoiceEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getInvoiceNumber());
        statement.bindString(3, entity.getDateTime());
        statement.bindString(4, entity.getCustomerName());
        statement.bindString(5, entity.getCustomerPhone());
        statement.bindString(6, entity.getItemsJson());
        statement.bindDouble(7, entity.getSubtotal());
        statement.bindString(8, entity.getDiscountType());
        statement.bindDouble(9, entity.getDiscountValue());
        statement.bindDouble(10, entity.getFinalAmount());
        statement.bindString(11, entity.getSavedFilePath());
      }
    };
    this.__updateAdapterOfInvoiceEntity = new EntityDeletionOrUpdateAdapter<InvoiceEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `invoices` SET `id` = ?,`invoiceNumber` = ?,`dateTime` = ?,`customerName` = ?,`customerPhone` = ?,`itemsJson` = ?,`subtotal` = ?,`discountType` = ?,`discountValue` = ?,`finalAmount` = ?,`savedFilePath` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final InvoiceEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getInvoiceNumber());
        statement.bindString(3, entity.getDateTime());
        statement.bindString(4, entity.getCustomerName());
        statement.bindString(5, entity.getCustomerPhone());
        statement.bindString(6, entity.getItemsJson());
        statement.bindDouble(7, entity.getSubtotal());
        statement.bindString(8, entity.getDiscountType());
        statement.bindDouble(9, entity.getDiscountValue());
        statement.bindDouble(10, entity.getFinalAmount());
        statement.bindString(11, entity.getSavedFilePath());
        statement.bindLong(12, entity.getId());
      }
    };
    this.__preparedStmtOfUpdateInvoiceMeta = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE invoices SET invoiceNumber = ?, savedFilePath = ? WHERE id = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insert(final InvoiceEntity invoice, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfInvoiceEntity.insertAndReturnId(invoice);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final InvoiceEntity invoice, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfInvoiceEntity.handle(invoice);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateInvoiceMeta(final int id, final String number, final String path,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateInvoiceMeta.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, number);
        _argIndex = 2;
        _stmt.bindString(_argIndex, path);
        _argIndex = 3;
        _stmt.bindLong(_argIndex, id);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfUpdateInvoiceMeta.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<InvoiceEntity>> getAllInvoices() {
    final String _sql = "SELECT * FROM invoices ORDER BY id DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"invoices"}, new Callable<List<InvoiceEntity>>() {
      @Override
      @NonNull
      public List<InvoiceEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfInvoiceNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "invoiceNumber");
          final int _cursorIndexOfDateTime = CursorUtil.getColumnIndexOrThrow(_cursor, "dateTime");
          final int _cursorIndexOfCustomerName = CursorUtil.getColumnIndexOrThrow(_cursor, "customerName");
          final int _cursorIndexOfCustomerPhone = CursorUtil.getColumnIndexOrThrow(_cursor, "customerPhone");
          final int _cursorIndexOfItemsJson = CursorUtil.getColumnIndexOrThrow(_cursor, "itemsJson");
          final int _cursorIndexOfSubtotal = CursorUtil.getColumnIndexOrThrow(_cursor, "subtotal");
          final int _cursorIndexOfDiscountType = CursorUtil.getColumnIndexOrThrow(_cursor, "discountType");
          final int _cursorIndexOfDiscountValue = CursorUtil.getColumnIndexOrThrow(_cursor, "discountValue");
          final int _cursorIndexOfFinalAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "finalAmount");
          final int _cursorIndexOfSavedFilePath = CursorUtil.getColumnIndexOrThrow(_cursor, "savedFilePath");
          final List<InvoiceEntity> _result = new ArrayList<InvoiceEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final InvoiceEntity _item;
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final String _tmpInvoiceNumber;
            _tmpInvoiceNumber = _cursor.getString(_cursorIndexOfInvoiceNumber);
            final String _tmpDateTime;
            _tmpDateTime = _cursor.getString(_cursorIndexOfDateTime);
            final String _tmpCustomerName;
            _tmpCustomerName = _cursor.getString(_cursorIndexOfCustomerName);
            final String _tmpCustomerPhone;
            _tmpCustomerPhone = _cursor.getString(_cursorIndexOfCustomerPhone);
            final String _tmpItemsJson;
            _tmpItemsJson = _cursor.getString(_cursorIndexOfItemsJson);
            final double _tmpSubtotal;
            _tmpSubtotal = _cursor.getDouble(_cursorIndexOfSubtotal);
            final String _tmpDiscountType;
            _tmpDiscountType = _cursor.getString(_cursorIndexOfDiscountType);
            final double _tmpDiscountValue;
            _tmpDiscountValue = _cursor.getDouble(_cursorIndexOfDiscountValue);
            final double _tmpFinalAmount;
            _tmpFinalAmount = _cursor.getDouble(_cursorIndexOfFinalAmount);
            final String _tmpSavedFilePath;
            _tmpSavedFilePath = _cursor.getString(_cursorIndexOfSavedFilePath);
            _item = new InvoiceEntity(_tmpId,_tmpInvoiceNumber,_tmpDateTime,_tmpCustomerName,_tmpCustomerPhone,_tmpItemsJson,_tmpSubtotal,_tmpDiscountType,_tmpDiscountValue,_tmpFinalAmount,_tmpSavedFilePath);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getInvoiceById(final int id,
      final Continuation<? super InvoiceEntity> $completion) {
    final String _sql = "SELECT * FROM invoices WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<InvoiceEntity>() {
      @Override
      @Nullable
      public InvoiceEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfInvoiceNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "invoiceNumber");
          final int _cursorIndexOfDateTime = CursorUtil.getColumnIndexOrThrow(_cursor, "dateTime");
          final int _cursorIndexOfCustomerName = CursorUtil.getColumnIndexOrThrow(_cursor, "customerName");
          final int _cursorIndexOfCustomerPhone = CursorUtil.getColumnIndexOrThrow(_cursor, "customerPhone");
          final int _cursorIndexOfItemsJson = CursorUtil.getColumnIndexOrThrow(_cursor, "itemsJson");
          final int _cursorIndexOfSubtotal = CursorUtil.getColumnIndexOrThrow(_cursor, "subtotal");
          final int _cursorIndexOfDiscountType = CursorUtil.getColumnIndexOrThrow(_cursor, "discountType");
          final int _cursorIndexOfDiscountValue = CursorUtil.getColumnIndexOrThrow(_cursor, "discountValue");
          final int _cursorIndexOfFinalAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "finalAmount");
          final int _cursorIndexOfSavedFilePath = CursorUtil.getColumnIndexOrThrow(_cursor, "savedFilePath");
          final InvoiceEntity _result;
          if (_cursor.moveToFirst()) {
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final String _tmpInvoiceNumber;
            _tmpInvoiceNumber = _cursor.getString(_cursorIndexOfInvoiceNumber);
            final String _tmpDateTime;
            _tmpDateTime = _cursor.getString(_cursorIndexOfDateTime);
            final String _tmpCustomerName;
            _tmpCustomerName = _cursor.getString(_cursorIndexOfCustomerName);
            final String _tmpCustomerPhone;
            _tmpCustomerPhone = _cursor.getString(_cursorIndexOfCustomerPhone);
            final String _tmpItemsJson;
            _tmpItemsJson = _cursor.getString(_cursorIndexOfItemsJson);
            final double _tmpSubtotal;
            _tmpSubtotal = _cursor.getDouble(_cursorIndexOfSubtotal);
            final String _tmpDiscountType;
            _tmpDiscountType = _cursor.getString(_cursorIndexOfDiscountType);
            final double _tmpDiscountValue;
            _tmpDiscountValue = _cursor.getDouble(_cursorIndexOfDiscountValue);
            final double _tmpFinalAmount;
            _tmpFinalAmount = _cursor.getDouble(_cursorIndexOfFinalAmount);
            final String _tmpSavedFilePath;
            _tmpSavedFilePath = _cursor.getString(_cursorIndexOfSavedFilePath);
            _result = new InvoiceEntity(_tmpId,_tmpInvoiceNumber,_tmpDateTime,_tmpCustomerName,_tmpCustomerPhone,_tmpItemsJson,_tmpSubtotal,_tmpDiscountType,_tmpDiscountValue,_tmpFinalAmount,_tmpSavedFilePath);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<InvoiceEntity>> getInvoicesByPhone(final String phone) {
    final String _sql = "SELECT * FROM invoices WHERE customerPhone = ? ORDER BY id DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, phone);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"invoices"}, new Callable<List<InvoiceEntity>>() {
      @Override
      @NonNull
      public List<InvoiceEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfInvoiceNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "invoiceNumber");
          final int _cursorIndexOfDateTime = CursorUtil.getColumnIndexOrThrow(_cursor, "dateTime");
          final int _cursorIndexOfCustomerName = CursorUtil.getColumnIndexOrThrow(_cursor, "customerName");
          final int _cursorIndexOfCustomerPhone = CursorUtil.getColumnIndexOrThrow(_cursor, "customerPhone");
          final int _cursorIndexOfItemsJson = CursorUtil.getColumnIndexOrThrow(_cursor, "itemsJson");
          final int _cursorIndexOfSubtotal = CursorUtil.getColumnIndexOrThrow(_cursor, "subtotal");
          final int _cursorIndexOfDiscountType = CursorUtil.getColumnIndexOrThrow(_cursor, "discountType");
          final int _cursorIndexOfDiscountValue = CursorUtil.getColumnIndexOrThrow(_cursor, "discountValue");
          final int _cursorIndexOfFinalAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "finalAmount");
          final int _cursorIndexOfSavedFilePath = CursorUtil.getColumnIndexOrThrow(_cursor, "savedFilePath");
          final List<InvoiceEntity> _result = new ArrayList<InvoiceEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final InvoiceEntity _item;
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final String _tmpInvoiceNumber;
            _tmpInvoiceNumber = _cursor.getString(_cursorIndexOfInvoiceNumber);
            final String _tmpDateTime;
            _tmpDateTime = _cursor.getString(_cursorIndexOfDateTime);
            final String _tmpCustomerName;
            _tmpCustomerName = _cursor.getString(_cursorIndexOfCustomerName);
            final String _tmpCustomerPhone;
            _tmpCustomerPhone = _cursor.getString(_cursorIndexOfCustomerPhone);
            final String _tmpItemsJson;
            _tmpItemsJson = _cursor.getString(_cursorIndexOfItemsJson);
            final double _tmpSubtotal;
            _tmpSubtotal = _cursor.getDouble(_cursorIndexOfSubtotal);
            final String _tmpDiscountType;
            _tmpDiscountType = _cursor.getString(_cursorIndexOfDiscountType);
            final double _tmpDiscountValue;
            _tmpDiscountValue = _cursor.getDouble(_cursorIndexOfDiscountValue);
            final double _tmpFinalAmount;
            _tmpFinalAmount = _cursor.getDouble(_cursorIndexOfFinalAmount);
            final String _tmpSavedFilePath;
            _tmpSavedFilePath = _cursor.getString(_cursorIndexOfSavedFilePath);
            _item = new InvoiceEntity(_tmpId,_tmpInvoiceNumber,_tmpDateTime,_tmpCustomerName,_tmpCustomerPhone,_tmpItemsJson,_tmpSubtotal,_tmpDiscountType,_tmpDiscountValue,_tmpFinalAmount,_tmpSavedFilePath);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getInvoicesByDatePrefix(final String datePrefix,
      final Continuation<? super List<InvoiceEntity>> $completion) {
    final String _sql = "SELECT * FROM invoices WHERE dateTime LIKE ? || '%' ORDER BY id DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, datePrefix);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<InvoiceEntity>>() {
      @Override
      @NonNull
      public List<InvoiceEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfInvoiceNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "invoiceNumber");
          final int _cursorIndexOfDateTime = CursorUtil.getColumnIndexOrThrow(_cursor, "dateTime");
          final int _cursorIndexOfCustomerName = CursorUtil.getColumnIndexOrThrow(_cursor, "customerName");
          final int _cursorIndexOfCustomerPhone = CursorUtil.getColumnIndexOrThrow(_cursor, "customerPhone");
          final int _cursorIndexOfItemsJson = CursorUtil.getColumnIndexOrThrow(_cursor, "itemsJson");
          final int _cursorIndexOfSubtotal = CursorUtil.getColumnIndexOrThrow(_cursor, "subtotal");
          final int _cursorIndexOfDiscountType = CursorUtil.getColumnIndexOrThrow(_cursor, "discountType");
          final int _cursorIndexOfDiscountValue = CursorUtil.getColumnIndexOrThrow(_cursor, "discountValue");
          final int _cursorIndexOfFinalAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "finalAmount");
          final int _cursorIndexOfSavedFilePath = CursorUtil.getColumnIndexOrThrow(_cursor, "savedFilePath");
          final List<InvoiceEntity> _result = new ArrayList<InvoiceEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final InvoiceEntity _item;
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final String _tmpInvoiceNumber;
            _tmpInvoiceNumber = _cursor.getString(_cursorIndexOfInvoiceNumber);
            final String _tmpDateTime;
            _tmpDateTime = _cursor.getString(_cursorIndexOfDateTime);
            final String _tmpCustomerName;
            _tmpCustomerName = _cursor.getString(_cursorIndexOfCustomerName);
            final String _tmpCustomerPhone;
            _tmpCustomerPhone = _cursor.getString(_cursorIndexOfCustomerPhone);
            final String _tmpItemsJson;
            _tmpItemsJson = _cursor.getString(_cursorIndexOfItemsJson);
            final double _tmpSubtotal;
            _tmpSubtotal = _cursor.getDouble(_cursorIndexOfSubtotal);
            final String _tmpDiscountType;
            _tmpDiscountType = _cursor.getString(_cursorIndexOfDiscountType);
            final double _tmpDiscountValue;
            _tmpDiscountValue = _cursor.getDouble(_cursorIndexOfDiscountValue);
            final double _tmpFinalAmount;
            _tmpFinalAmount = _cursor.getDouble(_cursorIndexOfFinalAmount);
            final String _tmpSavedFilePath;
            _tmpSavedFilePath = _cursor.getString(_cursorIndexOfSavedFilePath);
            _item = new InvoiceEntity(_tmpId,_tmpInvoiceNumber,_tmpDateTime,_tmpCustomerName,_tmpCustomerPhone,_tmpItemsJson,_tmpSubtotal,_tmpDiscountType,_tmpDiscountValue,_tmpFinalAmount,_tmpSavedFilePath);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<InvoiceEntity>> searchInvoices(final String query) {
    final String _sql = "SELECT * FROM invoices WHERE invoiceNumber LIKE '%' || ? || '%' OR customerName LIKE '%' || ? || '%' OR customerPhone LIKE '%' || ? || '%' ORDER BY id DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 3);
    int _argIndex = 1;
    _statement.bindString(_argIndex, query);
    _argIndex = 2;
    _statement.bindString(_argIndex, query);
    _argIndex = 3;
    _statement.bindString(_argIndex, query);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"invoices"}, new Callable<List<InvoiceEntity>>() {
      @Override
      @NonNull
      public List<InvoiceEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfInvoiceNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "invoiceNumber");
          final int _cursorIndexOfDateTime = CursorUtil.getColumnIndexOrThrow(_cursor, "dateTime");
          final int _cursorIndexOfCustomerName = CursorUtil.getColumnIndexOrThrow(_cursor, "customerName");
          final int _cursorIndexOfCustomerPhone = CursorUtil.getColumnIndexOrThrow(_cursor, "customerPhone");
          final int _cursorIndexOfItemsJson = CursorUtil.getColumnIndexOrThrow(_cursor, "itemsJson");
          final int _cursorIndexOfSubtotal = CursorUtil.getColumnIndexOrThrow(_cursor, "subtotal");
          final int _cursorIndexOfDiscountType = CursorUtil.getColumnIndexOrThrow(_cursor, "discountType");
          final int _cursorIndexOfDiscountValue = CursorUtil.getColumnIndexOrThrow(_cursor, "discountValue");
          final int _cursorIndexOfFinalAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "finalAmount");
          final int _cursorIndexOfSavedFilePath = CursorUtil.getColumnIndexOrThrow(_cursor, "savedFilePath");
          final List<InvoiceEntity> _result = new ArrayList<InvoiceEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final InvoiceEntity _item;
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final String _tmpInvoiceNumber;
            _tmpInvoiceNumber = _cursor.getString(_cursorIndexOfInvoiceNumber);
            final String _tmpDateTime;
            _tmpDateTime = _cursor.getString(_cursorIndexOfDateTime);
            final String _tmpCustomerName;
            _tmpCustomerName = _cursor.getString(_cursorIndexOfCustomerName);
            final String _tmpCustomerPhone;
            _tmpCustomerPhone = _cursor.getString(_cursorIndexOfCustomerPhone);
            final String _tmpItemsJson;
            _tmpItemsJson = _cursor.getString(_cursorIndexOfItemsJson);
            final double _tmpSubtotal;
            _tmpSubtotal = _cursor.getDouble(_cursorIndexOfSubtotal);
            final String _tmpDiscountType;
            _tmpDiscountType = _cursor.getString(_cursorIndexOfDiscountType);
            final double _tmpDiscountValue;
            _tmpDiscountValue = _cursor.getDouble(_cursorIndexOfDiscountValue);
            final double _tmpFinalAmount;
            _tmpFinalAmount = _cursor.getDouble(_cursorIndexOfFinalAmount);
            final String _tmpSavedFilePath;
            _tmpSavedFilePath = _cursor.getString(_cursorIndexOfSavedFilePath);
            _item = new InvoiceEntity(_tmpId,_tmpInvoiceNumber,_tmpDateTime,_tmpCustomerName,_tmpCustomerPhone,_tmpItemsJson,_tmpSubtotal,_tmpDiscountType,_tmpDiscountValue,_tmpFinalAmount,_tmpSavedFilePath);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
